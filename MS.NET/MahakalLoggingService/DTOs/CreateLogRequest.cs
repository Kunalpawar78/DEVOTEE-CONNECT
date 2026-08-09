namespace MahakalLoggingService.DTOs;

public class CreateLogRequest
{
    public string Level { get; set; } = "INFO";
    public string Source { get; set; } = "";
    public string Message { get; set; } = "";
    public string? ExceptionDetails { get; set; }
    public string? UserEmail { get; set; }
    public string? HttpMethod { get; set; }
    public string? Path { get; set; }
    public int? StatusCode { get; set; }
    public long? DurationMs { get; set; }
}