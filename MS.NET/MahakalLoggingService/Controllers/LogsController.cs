using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using Serilog;
using MahakalLoggingService.Data;
using MahakalLoggingService.DTOs;
using MahakalLoggingService.Models;

namespace MahakalLoggingService.Controllers;

[ApiController]
[Route("api/logs")]
public class LogsController : ControllerBase
{
    private readonly LogDbContext _db;

    public LogsController(LogDbContext db)
    {
        _db = db;
    }

    [HttpPost]
    public async Task<IActionResult> Create([FromBody] CreateLogRequest request)
    {
        var entry = new LogEntry
        {
            Level = request.Level,
            Source = request.Source,
            Message = request.Message,
            ExceptionDetails = request.ExceptionDetails,
            UserEmail = request.UserEmail,
            HttpMethod = request.HttpMethod,
            Path = request.Path,
            StatusCode = request.StatusCode,
            DurationMs = request.DurationMs,
            Timestamp = DateTime.UtcNow
        };

        _db.Logs.Add(entry);
        await _db.SaveChangesAsync();

        // Write to the physical log file via Serilog — this is what actually
        // satisfies "save to a particular file", independent of the SQLite record.
        var logLine = "{Method} {Path} -> {StatusCode} ({DurationMs}ms) | User: {UserEmail} | {Message}";
        switch (request.Level)
        {
            case "ERROR":
                Log.Error(logLine, request.HttpMethod, request.Path, request.StatusCode, request.DurationMs, request.UserEmail ?? "anonymous", request.Message);
                break;
            case "WARN":
                Log.Warning(logLine, request.HttpMethod, request.Path, request.StatusCode, request.DurationMs, request.UserEmail ?? "anonymous", request.Message);
                break;
            default:
                Log.Information(logLine, request.HttpMethod, request.Path, request.StatusCode, request.DurationMs, request.UserEmail ?? "anonymous", request.Message);
                break;
        }

        return Ok(new { success = true });
    }

    [HttpGet]
    public async Task<IActionResult> GetAll(
        [FromQuery] string? level,
        [FromQuery] string? search,
        [FromQuery] int page = 0,
        [FromQuery] int size = 50)
    {
        var query = _db.Logs.AsQueryable();

        if (!string.IsNullOrEmpty(level))
            query = query.Where(l => l.Level == level);

        if (!string.IsNullOrEmpty(search))
            query = query.Where(l => l.Path!.Contains(search) || l.Message.Contains(search) || (l.UserEmail != null && l.UserEmail.Contains(search)));

        var total = await query.CountAsync();
        var results = await query.OrderByDescending(l => l.Timestamp).Skip(page * size).Take(size).ToListAsync();

        return Ok(new { content = results, totalElements = total, page, size });
    }
}