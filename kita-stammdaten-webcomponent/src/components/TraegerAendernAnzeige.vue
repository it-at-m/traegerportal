<template>
  <muc-descriptionlist-element
    term="Name"
    :description="aenderungen?.name"
  />
  <muc-descriptionlist-element
    term="Rechtsform"
    :description="aenderungen?.traegerform"
  />
  <muc-descriptionlist-element
    term="Strasse"
    :description="aenderungen?.adresse?.strasse"
  />
  <muc-descriptionlist-element
    term="Hausnummer"
    :description="aenderungen?.adresse?.hausnummer"
  />
  <muc-descriptionlist-element
    term="Hausnummernzusatz"
    :description="aenderungen?.adresse?.adresszusatz"
  />
  <muc-descriptionlist-element
    term="Adresszusatz"
    :description="
      aenderungen?.adresse?.adresszusatz2
    "
  />
  <muc-descriptionlist-element
    term="Postleitzahl"
    :description="aenderungen?.adresse?.plz"
  />
  <muc-descriptionlist-element
    term="Ort"
    :description="aenderungen?.adresse?.ort"
  />
  <muc-descriptionlist-element
    term="Telefon"
    :description="aenderungen?.kontaktdaten?.telefon"
  />
  <muc-descriptionlist-element
    term="Fax"
    :description="aenderungen?.kontaktdaten?.fax"
  />
  <muc-descriptionlist-element
    term="E-Mail-Adresse"
    :description="aenderungen?.kontaktdaten?.email"
  />
  <muc-descriptionlist-element
    term="Webseite"
    :description="
      aenderungen?.kontaktdaten?.homepageUrl
    "
  />
</template>

<script setup lang="ts" generic="T extends object">
import type { TraegerAenderungenDTO } from "@/types/VorgangDTO.ts";

import MucDescriptionlistElement from "./MucDescriptionlistElement.vue";

defineProps<{
  aenderungen: TraegerAenderungenDTO;
}>();
</script>

<style scoped></style>
```
