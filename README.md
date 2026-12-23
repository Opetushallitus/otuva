# Opetushallituksen tunnistus- ja valtuutuspalvelu OTUVA

OTUVA koostuu useasta sovelluksesta, jotka yhdessä muodostavat Opetushallituksen tunnistus- ja valtuutuspalvelun.

- Käyttöoikeuspalvelu ([Palvelukortti](https://wiki.eduuni.fi/display/OPHPALV/Kayttooikeuspalvelun+palvelukortti), [lähdekoodi](kayttooikeus-service))
- cas-virkailija ([Palvelukortti](https://wiki.eduuni.fi/display/OPHPALV/Autentikaatiopalvelu+CAS), [lähdekoodi](cas-virkailija))
- cas-oppija ([Palvelukortti](https://wiki.eduuni.fi/display/ophpolku/CAS-oppija), [lähdekoodi](cas-oppija))
- service-provider ([lähdekoodi](https://github.com/Opetushallitus/service-provider))

`infra`-, `e2e-tests`- ja `scripts/ci`-hakemistojen JavaScript-riippuvuuksia hallitaan Corepackin kautta käytettävällä pnpm 12.21.0:lla. Repositoryn skriptit ottavat Corepackin käyttöön ja asentavat riippuvuudet commitoiduista pnpm-lukitustiedostoista.
