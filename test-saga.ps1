$u = "http://localhost:8080"; $l = $u; $r = $u
$n = Get-Random

function Post($url, $body, $token) {
  $h = @{}; if ($token) { $h.Authorization = "Bearer $token" }
  Invoke-RestMethod -Method Post -Uri $url -Headers $h -ContentType "application/json" -Body ($body | ConvertTo-Json)
}
function Reg($role) {
  (Post "$u/api/auth/register" @{email="$role$n@test.com"; password="password123"; firstName="Test"; lastName=$role; role=$role}).token
}

$mentor = Reg "MENTOR"
$student = Reg "STUDENT"
$mentorId = ((Invoke-RestMethod "$u/api/mentors?size=1000").content | Select-Object -Last 1).id
$start = (Get-Date).AddDays(3).ToString("yyyy-MM-ddTHH:mm:ss")

$lesson = Post "$l/api/lessons" @{mentorId=$mentorId; topic="Java"; startTime=$start; durationMinutes=60} $student
"Booked lesson $($lesson.id)"

Invoke-RestMethod -Method Patch -Uri "$l/api/lessons/$($lesson.id)/status" -Headers @{Authorization="Bearer $mentor"} -ContentType "application/json" -Body '{"newStatus":"COMPLETED"}'

Read-Host "Delete mentor $mentorId and press Enter"
Post "$r/api/lessons/$($lesson.id)/review" @{comment="Great"; rating=5} $student
Start-Sleep -Seconds 3
Invoke-RestMethod "$r/api/mentors/$mentorId/reviews" | ConvertTo-Json -Depth 4
(Invoke-RestMethod "$u/api/mentors?size=1000").content | Where-Object id -eq $mentorId