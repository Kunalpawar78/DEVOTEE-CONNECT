using Microsoft.EntityFrameworkCore;
using MahakalLoggingService.Models;

namespace MahakalLoggingService.Data;

public class LogDbContext : DbContext
{
    public LogDbContext(DbContextOptions<LogDbContext> options) : base(options) { }
    public DbSet<LogEntry> Logs => Set<LogEntry>();
}