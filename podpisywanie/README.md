# Podpisywanie NonClient.exe (Azure Trusted Signing)

Po podpisaniu Windows uzna wydawcę i Inteligentna kontrola aplikacji przestanie blokować plik.
Usługa może się teraz nazywać **Artifact Signing**: Microsoft zmieniał tę nazwę.

## 1. Konto (jednorazowo, w przeglądarce)
1. Załóż konto na portal.azure.com i dodaj płatność.
2. Utwórz zasób **Trusted Signing Account** w regionie **West Europe**, plan **Basic** (ok. 10 $ miesięcznie).
3. W zasobie wejdź w **Identity validation → New → Public → Individual** i przejdź weryfikację dowodem.
   Jeśli nie widzisz opcji *Individual* dla Polski, ta droga jest dla Ciebie zamknięta. Zostaje wtedy Certum (punkt 5).
4. Po zatwierdzeniu wejdź w **Certificate profiles → Create → Public Trust** i podaj nazwę, np. `nonclient`.
5. Wejdź w **Access control (IAM) → Add role assignment** i nadaj swojemu kontu rolę
   **Trusted Signing Certificate Profile Signer**.

## 2. Narzędzia na Windows (jednorazowo, PowerShell)
Wszystkie te narzędzia mają podpis Microsoftu, więc Inteligentna kontrola aplikacji ich nie zablokuje.
```powershell
winget install -e --id Microsoft.Azure.TrustedSigningClientTools
winget install -e --id Microsoft.AzureCLI
```
Zamknij PowerShell i otwórz go ponownie, potem:
```powershell
az login
```

## 3. Plik metadata.json
Utwórz `C:\podpis\metadata.json` i wpisz swoje nazwy z punktu 1:
```json
{
  "Endpoint": "https://weu.codesigning.azure.net",
  "CodeSigningAccountName": "NAZWA-KONTA-SIGNING",
  "CertificateProfileName": "nonclient"
}
```

## 4. Podpisanie (przy każdej nowej wersji exe)
Wklej do PowerShella. Zapisanie tego jako pliku `.ps1` nic nie da, bo niepodpisany skrypt też może zostać zablokowany.
```powershell
$dirs = "$env:LOCALAPPDATA","$env:ProgramFiles","${env:ProgramFiles(x86)}"
$dlib = (Get-ChildItem $dirs -Recurse -Filter Azure.CodeSigning.Dlib.dll -ErrorAction SilentlyContinue | Where-Object FullName -match 'x64' | Select-Object -First 1).FullName
$signtool = (Get-ChildItem $dirs -Recurse -Filter signtool.exe -ErrorAction SilentlyContinue | Where-Object FullName -match 'x64' | Select-Object -Last 1).FullName
& $signtool sign /v /fd SHA256 /tr "http://timestamp.acs.microsoft.com" /td SHA256 /dlib $dlib /dmdf "C:\podpis\metadata.json" "$env:USERPROFILE\Downloads\NonClient.exe"
```
Sprawdzenie: kliknij plik prawym przyciskiem → **Właściwości → Podpisy cyfrowe**. Powinno tam być Twoje imię i nazwisko.

Uwaga: launcher pobiera aktualizacje jako `NonClient-new.exe`. Każdą nową wersję trzeba podpisać tak samo, inaczej znów zostanie zablokowana.

## 5. Gdy Azure nie przyjmie osoby prywatnej z Polski: Certum
Certum (polski urząd certyfikacji) sprzedaje certyfikat **Open Source Code Signing** dla osób prywatnych.
Kod projektu musi być publiczny. Podpisuje się wtedy przez aplikację **SimplySign Desktop** i ten sam `signtool`:
```powershell
& $signtool sign /v /fd SHA256 /tr "http://time.certum.pl" /td SHA256 /n "Open Source Developer, IMIE NAZWISKO" "$env:USERPROFILE\Downloads\NonClient.exe"
```
