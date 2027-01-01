$u = "http://localhost:8080"
$n = Get-Random

# реєструє користувача та повертає його токен
function Reg($role) {
  $body = @{email="$role$n@test.com"; password="password123"; firstName="Test"; lastName=$role; role=$role} | ConvertTo-Json
  (Invoke-RestMethod -Method Post -Uri "$u/api/auth/register" -ContentType "application/json" -Body $body).token
}

$null = Reg "MENTOR"
$student = Reg "STUDENT"
$mentorId = ((Invoke-RestMethod "$u/api/mentors?size=1000").content | Select-Object -Last 1).id
$start = (Get-Date).AddDays(5).ToString("yyyy-MM-ddTHH:mm:ss")
$json = @{mentorId=$mentorId; topic="Java"; startTime=$start; durationMinutes=60} | ConvertTo-Json

# HttpClient вміє відправити запит, не чекаючи відповіді на попередній
Add-Type -AssemblyName System.Net.Http
$client = [System.Net.Http.HttpClient]::new()
$client.DefaultRequestHeaders.Add("Authorization", "Bearer $student")

$tasks = foreach ($i in 1..2) {
  $content = [System.Net.Http.StringContent]::new($json, [System.Text.Encoding]::UTF8, "application/json")
  $client.PostAsync("$u/api/lessons", $content)
}

# виводить коди обох відповідей
foreach ($t in $tasks) { [int]$t.Result.StatusCode }