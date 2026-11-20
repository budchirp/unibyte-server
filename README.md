<div align="center">
    <h1>trash-server</h1>
    <h2>Trash Server: Spring boot backend for Trash services</h2>
</div>

<div align="center">
  <img alt="Stargazers" src="https://img.shields.io/github/stars/budchirp/trash-server?style=for-the-badge&colorA=0b1221&colorB=ff8e8e" />
  <img alt="Last commit" src="https://img.shields.io/github/last-commit/budchirp/trash-server?style=for-the-badge&colorA=0b1221&colorB=BDB0E4" />
  <img alt="Issues" src="https://img.shields.io/github/issues/budchirp/trash-server?style=for-the-badge&colorA=0b1221&colorB=FBC19D" />
</div>

## Configuration

Runtime configuration is environment-driven. At minimum, set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`
outside local development.

## Image uploads

Profile pictures and application icons use verified direct-to-S3 uploads with an explicit completion
step. Image records track their own cleanup schedule; no separate deletion table is used.
