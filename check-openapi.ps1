# Read-only smoke test for the running MVC applications.
$ErrorActionPreference = 'Stop'
$ports = @{ user = 8080; device = 8081; ingestion = 8082; usage = 8083; insight = 8085 }
$counts = @{ user = 4; device = 6; ingestion = 1; usage = 1; insight = 2 }

function Test-SwaggerPage($port) {
    $page = Invoke-WebRequest "http://localhost:$port/swagger-ui.html" -UseBasicParsing -TimeoutSec 20
    if ($page.Content -notmatch 'swagger-ui') { throw "Missing Swagger UI on $port" }
}

Test-SwaggerPage 9000
$config = Invoke-RestMethod 'http://localhost:9000/v3/api-docs/swagger-config'
foreach ($service in $ports.Keys) {
    $port = $ports[$service]
    Test-SwaggerPage $port
    $spec = Invoke-RestMethod "http://localhost:$port/v3/api-docs" -TimeoutSec 30
    $count = 0
    foreach ($path in $spec.paths.PSObject.Properties) {
        foreach ($method in $path.Value.PSObject.Properties) {
            if ($method.Name -notin 'get','post','put','delete','patch') { continue }
            $operation = $method.Value
            if (!$operation.summary -or !$operation.responses) {
                throw "Missing documentation for $($method.Name) $($path.Name)"
            }
            $count++
        }
    }
    if (!$spec.openapi -or $count -ne $counts[$service]) { throw "Unexpected $service contract ($count operations)" }
    if ($service -ne 'usage') {
        $url = "/v3/api-docs/$service"
        if ($url -notin $config.urls.url) { throw "Missing Swagger entry for $service" }
        $proxy = Invoke-RestMethod "http://localhost:9000$url" -TimeoutSec 30
        if ($proxy.servers[0].url -ne '/' -or $proxy.components.securitySchemes.bearerAuth.scheme -ne 'bearer' -or
            $proxy.info.title -ne $spec.info.title) { throw "Unexpected gateway document for $service" }
    }
    Write-Output "$service passed ($count operations)"
}
