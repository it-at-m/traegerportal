<template>
  <h2 class="traegerportal-ueberschrift container">
    <muc-icon icon="file" />Meine weiteren Vorgänge
  </h2>
  <traegerportal-triple-slider
    v-if="vorgaenge && vorgaenge.length > 0"
    :values="vorgaenge"
  >
    <template #default="{ element }">
      <vorgang-card
        :key="element.id"
        :vorgang="element"
        :vorgang-link="
          getUrlWithOriginAsBaseAndDefaultParams(detailsUrl ?? '', {
            vorgangId: element.id,
          }) ?? ''
        "
      />
    </template>
  </traegerportal-triple-slider>
</template>

<script setup lang="ts" generic="T extends object">
import { ref, watch } from "vue";

import StammdatenService from "@/api/einrichtungsverwaltung/StammdatenService";
import VorgaengeDTO from "@/types/VorgaengeDTO";
import { getUrlWithOriginAsBaseAndDefaultParams } from "@/util/constants";
import TraegerportalTripleSlider from "./TraegerportalTripleSlider.vue";
import VorgangCard from "./VorgangCard.vue";

const props = defineProps<{
  token: string;
  detailsUrl?: string;
}>();

const loading = ref<boolean>();
const dataLoadingError = ref<boolean>();

const vorgaenge = ref<VorgaengeDTO[]>();

const emit = defineEmits(["loadingError"]);

function loadVorgaenge() {
  console.debug("Loading vorgaenge...");

  if (!props.token) {
    console.debug("Skipping, because no token is known yet.");
    return;
  }

  loading.value = true;
  const service = new StammdatenService();
  service
    .getVorgaenge(props.token)
    .then((resp) => {
      if (resp.ok) {
        resp.json().then((response) => {
          vorgaenge.value = response.content as VorgaengeDTO[];

          // Assigne den Typen VorgaengeDTO, damit Methoden verwendet werden können
          vorgaenge.value.forEach((item: VorgaengeDTO) => {
            Object.setPrototypeOf(item, VorgaengeDTO.prototype);
          });

          dataLoadingError.value = false;
        });
      } else {
        resp.text().then((errBody) => {
          dataLoadingError.value = true;
          emit("loadingError");
          throw Error(errBody);
        });
      }
    })
    .catch((error) => {
      console.debug(error);
      dataLoadingError.value = true;
      emit("loadingError");
    })
    .finally(() => {
      loading.value = false;
    });
}

watch(
  () => props.token,
  (newToken, oldToken) => {
    if (newToken !== oldToken && !!newToken) {
      loadVorgaenge();
    }
  },
  { immediate: true }
);
</script>

<style scoped></style>
```
