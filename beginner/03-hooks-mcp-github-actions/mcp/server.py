from pathlib import Path
from mcp.server.fastmcp import FastMCP
from evidence import summarize

server = FastMCP("booking-build-evidence")
REPORTS = Path(__file__).resolve().parents[1] / "target" / "surefire-reports"

@server.tool()
def get_test_summary() -> dict:
    """Summarize existing local Maven test reports. Does not run tests or verify freshness."""
    return summarize(REPORTS)

if __name__ == "__main__":
    server.run(transport="stdio")
