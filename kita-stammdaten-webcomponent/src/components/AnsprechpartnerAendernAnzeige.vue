<template>
  <muc-descriptionlist-element
    term="Anrede"
    :description="formatAnrede(aenderungen?.anrede)"
  />
  <muc-descriptionlist-element
    term="Nachname"
    :description="aenderungen?.nachname"
  />
  <muc-descriptionlist-element
    term="Vorname"
    :description="aenderungen?.vorname"
  />
  <muc-descriptionlist-element
    term="Telefon"
    :description="aenderungen?.telefon"
  />
  <muc-descriptionlist-element
    term="EMail"
    :description="aenderungen?.email"
  />
  <muc-descriptionlist-element
    term="Rollen"
    :description="formatTraegerRollen(aenderungen)"
  />
  <muc-descriptionlist-element
    term="Bemerkung"
    :description="aenderungen?.bemerkung"
  />
</template>

<script setup lang="ts" generic="T extends object">
import type { AnsprechpartnerAenderungenDTO } from "@/types/VorgangDTO.ts";

import { formatAnrede, formatTraegerRollen } from "@/util/format.ts";
import MucDescriptionlistElement from "./MucDescriptionlistElement.vue";

defineProps<{
  aenderungen: AnsprechpartnerAenderungenDTO;
}>();
</script>

<style scoped></style>
```
