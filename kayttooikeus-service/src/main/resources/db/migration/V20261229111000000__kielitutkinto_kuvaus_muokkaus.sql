UPDATE text AS t
SET text = 'Yleisen kielitutkinnon suoritusten tallentaja'
    FROM kayttooikeus AS k
         JOIN palvelu AS p ON p.id = k.palvelu_id
WHERE t.textgroup_id = k.textgroup_id
  AND p.name = 'KIELITUTKINTOREKISTERI'
  AND k.rooli = 'YKI_TALLENNUS'
  AND t.lang = 'FI';