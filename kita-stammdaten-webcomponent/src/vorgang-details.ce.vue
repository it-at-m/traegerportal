<template>
  <!-- eslint-disable-next-line vue/no-v-html -->
  <div v-html="mucIconsSprite" />
  <!-- eslint-disable-next-line vue/no-v-html -->
  <div v-html="customIconsSprite" />
  <traegerportal-page
    :tagline="vorgang?.getBetreff()"
    :title="formatVorgangsart(vorgang)"
    :include-footer="true"
  >
    <template
      v-if="loggedIn && !dataLoadingError"
      #intro-content
    >
      <div>
        <b :class="`status-chip ${vorgang?.status?.status}`">
          {{ formatVorgangsstatus(vorgang?.status) }}
        </b>
      </div>
      <muc-label-value-display
        label="Aktenzeichen"
        :value="vorgang?.aktenzeichen"
      />
      <muc-label-value-display
        label="Letzte Änderung"
        :value="formatDate(vorgang?.letzteAenderung)"
      />
      <muc-button
        class="link-button"
        @click="scrollToAntwort"
      >
        Antwort schreiben
        <muc-icon icon="ext-link" />
      </muc-button>
    </template>
    <template
      v-if="loggedIn && !dataLoadingError"
      #footer
    >
      TODO
    </template>
    <template #content>
      <div v-if="loggedIn">
        <muc-spinner
          v-if="loading"
          size="200px"
          text="Lade Vorgänge ..."
        />
        <muc-callout
          v-else-if="dataLoadingError"
          type="error"
        >
          <template #content>
            <p>Die Vorgänge können derzeit nicht geladen werden.</p>
          </template>
        </muc-callout>
        <div
          v-else
          style="width: 100%"
        >
          <h2>Beantragte Änderungen</h2>
          <div style="height: 2000px"></div>
          <h2>Kommunikation</h2>
          <h2 id="antwort">Neue Nachricht</h2>
        </div>
      </div>
      <div v-else>
        <muc-callout type="info">
          <template #content>
            <p>Um diese Inhalte anzuzeigen, müssen Sie sich anmelden.</p>
          </template>
        </muc-callout>
      </div>
    </template>
  </traegerportal-page>
</template>

<script setup lang="ts">
import {
  MucButton,
  MucCallout,
  MucSpinner,
} from "@muenchen/muc-patternlab-vue";
import customIconsSprite from "@muenchen/muc-patternlab-vue/assets/icons/custom-icons.svg?raw";
import mucIconsSprite from "@muenchen/muc-patternlab-vue/assets/icons/muc-icons.svg?raw";
import { ref, watch } from "vue";

import StammdatenService from "@/api/einrichtungsverwaltung/StammdatenService";
import MucLabelValueDisplay from "./components/MucLabelValueDisplay.vue";
import TraegerportalPage from "./components/TraegerportalPage.vue";
import VorgangDTO from "./types/VorgangDTO";
import { AuthService } from "./util/AuthService.ts";
import {
  formatDate,
  formatVorgangsart,
  formatVorgangsstatus,
} from "./util/format.ts";

const { token, loggedIn } = new AuthService();

const vorgang = ref<VorgangDTO>();

const loading = ref<boolean>();
const dataLoadingError = ref<boolean>();
const emit = defineEmits(["loadingError", "unknownTraeger"]);

function getVorgangId() {
  const queryString = window.location.search;
  const urlParams = new URLSearchParams(queryString);
  const vorgangId = urlParams.get("vorgangId");

  return vorgangId;
}

function loadVorgang(vorgangId: string | null) {
  console.debug("Loading Vorgang...");

  if (!token.value) {
    console.debug("Skipping, because no token is known yet.");
    return;
  }
  if (!vorgangId) {
    console.debug("Skipping, because no vorgangId is specified.");
    return;
  }

  loading.value = true;
  const service = new StammdatenService();
  service
    .getVorgang(token.value, vorgangId)
    .then((resp) => {
      if (resp.ok) {
        resp.json().then((response: VorgangDTO) => {
          vorgang.value = response;

          // Assigne den Typen VorgangDTO, damit Methoden verwendet werden können
          Object.setPrototypeOf(vorgang.value, VorgangDTO.prototype);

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
      dataLoadingError.value = true;
      emit("loadingError");
      console.debug(error);
    })
    .finally(() => {
      loading.value = false;
    });
}

watch(
  token,
  (newToken) => {
    if (newToken) {
      loadVorgang(getVorgangId());
    }
  },
  { immediate: true }
);

function scrollToAntwort() {
  // webcomponent shadowdom isnt directly accessible. look for tag inside shadow-dom to scroll.
  const component = document.querySelector("vorgang-details");
  component?.shadowRoot
    ?.querySelector("#antwort")
    ?.scrollIntoView({ behavior: "smooth" });
}
</script>

<style>
@import "../public/style.css";

.status-chip {
  border: 1px solid;
}
</style>
