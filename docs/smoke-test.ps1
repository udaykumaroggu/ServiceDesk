# Run this only after starting ServiceDesk. This creates a temporary ticket
# and deletes it while OPEN, so it does not affect existing sample tickets.
$ErrorActionPreference = "Stop"
$base = "http://127.0.0.1:8080"
$health = Invoke-RestMethod "$base/api/health"
if ($health.status -ne "UP") { throw "Application health check failed" }

$body = @{
    title = "Temporary API test"
    description = "Temporary record created to verify the REST endpoints."
    requesterEmail = "tester@example.com"
    category = "OTHER"
    priority = "LOW"
} | ConvertTo-Json

$created = Invoke-RestMethod -Method Post -Uri "$base/api/tickets" -ContentType "application/json" -Body $body
$id = $created.id
try {
    if ($created.status -ne "OPEN") { throw "New ticket must be OPEN" }
    $read = Invoke-RestMethod "$base/api/tickets/$id"
    if ($read.title -ne "Temporary API test") { throw "Ticket read failed" }
    $updateBody = @{
        title = "Updated API test"
        description = "Temporary record updated through the PUT endpoint."
        requesterEmail = "tester@example.com"
        category = "OTHER"
        priority = "MEDIUM"
    } | ConvertTo-Json
    $updated = Invoke-RestMethod -Method Put -Uri "$base/api/tickets/$id" -ContentType "application/json" -Body $updateBody
    if ($updated.title -ne "Updated API test") { throw "Update failed" }
    $found = Invoke-RestMethod "$base/api/tickets?search=Updated%20API%20test"
    if (-not ($found.content | Where-Object { $_.id -eq $id })) { throw "Search failed" }
    Write-Host "PASS: health, create, read, update and search."
}
finally {
    Invoke-RestMethod -Method Delete -Uri "$base/api/tickets/$id" | Out-Null
    Write-Host "Temporary ticket removed."
}
