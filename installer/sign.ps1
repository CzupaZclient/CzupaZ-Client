param([Parameter(Mandatory=$true)][string]$File)
$ErrorActionPreference = 'Stop'
$path = (Resolve-Path -LiteralPath $File).ProviderPath
$thumb = $env:CZUPAZ_CERT_THUMBPRINT
if ($thumb -notmatch '^[0-9a-fA-F]{40}$') { throw 'Set CZUPAZ_CERT_THUMBPRINT to the signing certificate thumbprint.' }
$tsa = [uri]$env:CZUPAZ_TIMESTAMP_URL
if (!$tsa.IsAbsoluteUri -or $tsa.Scheme -ne 'https') { throw 'Configure an HTTPS RFC3161 timestamp service.' }
$tool = (Get-Command signtool.exe -CommandType Application -ErrorAction Stop).Source
& $tool sign /sha1 $thumb /fd SHA256 /tr $tsa.AbsoluteUri /td SHA256 $path
if ($LASTEXITCODE -ne 0) { throw 'Signing failed.' }
& $tool verify /pa /all /tw $path
if ($LASTEXITCODE -ne 0) { throw 'Signature verification failed.' }
$sig = Get-AuthenticodeSignature -LiteralPath $path
if ($sig.Status -ne 'Valid' -or $sig.SignerCertificate.Thumbprint -ne $thumb -or !$sig.TimeStamperCertificate) {
 throw 'Missing timestamp, unexpected signer or invalid signature.'
}
