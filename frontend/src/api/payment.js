import axiosInstance from "./axiosInstance";
import paymentAxios from "./paymentAxios";

/**
 * Shared Razorpay checkout flow used by every booking type (Aarti, Darshan Pass,
 * Pooja Booking, Accommodation, Donation). Steps:
 *  1) Ask backend to open a Razorpay order for this reference.
 *  2) Launch Razorpay Checkout in the browser.
 *  3) On success, ask backend to verify the signature - the backend itself then
 *     confirms the underlying booking (or, for donations, creates the donation row).
 *
 * @param {Object} opts
 * @param {"AARTI"|"DARSHAN_PASS"|"POOJA_BOOKING"|"ACCOMMODATION"|"DONATION"} opts.referenceType
 * @param {number|null} opts.referenceId - null only for DONATION
 * @param {number} opts.amount
 * @param {{fullName:string,email:string}} opts.user
 * @param {Object} [opts.donationRequest] - required only when referenceType === "DONATION"
 * @param {(verifyResult:any) => void} opts.onSuccess
 * @param {(message:string) => void} opts.onError
 */
export async function payWithRazorpay({
  referenceType,
  referenceId,
  amount,
  user,
  donationRequest,
  onSuccess,
  onError,
}) {
  try {
    const { data: orderRes } = await paymentAxios.post(
      "/payments/create-order",
      {
        referenceType,
        referenceId,
        amount,
      },
    );
    const order = orderRes.data;

    const options = {
      key: order.razorpayKeyId,
      amount: Math.round(order.amount * 100),
      currency: order.currency,
      name: "Shree Mahakaleshwar Temple",
      description: `Payment for ${referenceType.replaceAll("_", " ")}`,
      order_id: order.razorpayOrderId,
      handler: async function (response) {
        try {
          const { data: verifyRes } = await paymentAxios.post(
            "/payments/verify",
            {
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature,
              donationRequest: donationRequest || null,
            },
          );
          onSuccess(verifyRes.data);
        } catch (err) {
          onError(
            err.response?.data?.message || "Payment verification failed.",
          );
        }
      },
      modal: {
        ondismiss: function () {
          onError(
            "Payment window closed before completion. Your booking remains pending.",
          );
        },
      },
      prefill: { name: user.fullName, email: user.email },
      theme: { color: "#7A1F2B" },
    };

    const rzp = new window.Razorpay(options);
    rzp.on("payment.failed", function () {
      onError("Payment failed. Please try again.");
    });
    rzp.open();
  } catch (err) {
    onError(
      err.response?.data?.message ||
        "Could not start payment. Please try again.",
    );
  }
}
