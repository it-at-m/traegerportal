<template>
  <muc-descriptionlist-element
    term="Name"
    :description="aenderungen?.name"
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
    term="EMail"
    :description="aenderungen?.kontaktdaten?.email"
  />
  <muc-descriptionlist-element
    term="Webseite"
    :description="aenderungen?.kontaktdaten?.homepageUrl"
  />
</template>

<script setup lang="ts" generic="T extends object">
import type { EinrichtungAenderungenDTO } from "@/types/VorgangDTO.ts";

import MucDescriptionlistElement from "./MucDescriptionlistElement.vue";

defineProps<{
  aenderungen: EinrichtungAenderungenDTO;
}>();
</script>

<style scoped></style>
```
