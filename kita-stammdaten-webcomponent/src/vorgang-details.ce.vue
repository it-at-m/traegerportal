<!-- eslint-disable vue/no-v-html -->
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
        <muc-icon icon="arrow-down" />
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
          text="Lade Vorgang ..."
        />
        <muc-callout
          v-else-if="dataLoadingError"
          type="error"
        >
          <template #content>
            <p>Der Vorgang kann derzeit nicht geladen werden.</p>
          </template>
        </muc-callout>
        <div
          v-else
          style="width: 100%"
        >
          <h2>Beantragte Änderungen</h2>
          <div>TODO</div>
          <h2>Kommunikation</h2>
          <div v-if="kommentare?.length == 0">Keine Nachrichten vorhanden.</div>
          <muc-accordion
            v-else
            id="kommentar-accordion"
            multiple
            :detail-page-margin="false"
            default-item="kommentar-accordion-item-0"
          >
            <template #default="{ onOpen, onClose, activeItems }">
              <muc-accordion-item
                v-for="(kommentar, index) in kommentare"
                :id="`kommentar-accordion-item-${index}`"
                :key="index"
                :header="formatAuthorCategory(kommentar.author)"
                :active-items="activeItems"
                @open="onOpen"
                @close="onClose"
              >
                <template #subtitle>
                  <span class="visually-hidden">Nachricht vom</span
                  >{{ formatDateTime(kommentar.datum) }}
                </template>
                <template #content>
                  <span v-html="formatMarkdown(kommentar)" />
                </template>
              </muc-accordion-item>
            </template>
          </muc-accordion>
          <h2 id="antwort">Neue Nachricht</h2>
          <div>TODO</div>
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
  MucAccordion,
  MucAccordionItem,
  MucButton,
  MucCallout,
  MucIcon,
  MucSpinner,
} from "@muenchen/muc-patternlab-vue";
import customIconsSprite from "@muenchen/muc-patternlab-vue/assets/icons/custom-icons.svg?raw";
import mucIconsSprite from "@muenchen/muc-patternlab-vue/assets/icons/muc-icons.svg?raw";
import { marked } from "marked";
import { ref, watch } from "vue";

import StammdatenService from "@/api/einrichtungsverwaltung/StammdatenService";
import MucLabelValueDisplay from "./components/MucLabelValueDisplay.vue";
import TraegerportalPage from "./components/TraegerportalPage.vue";
import KommentarDTO from "./types/KommentarDTO";
import VorgangDTO from "./types/VorgangDTO";
import { AuthService } from "./util/AuthService.ts";
import {
  formatAuthorCategory,
  formatDate,
  formatDateTime,
  formatVorgangsart,
  formatVorgangsstatus,
} from "./util/format.ts";

const { token, loggedIn } = new AuthService();

const vorgang = ref<VorgangDTO>();
const kommentare = ref<KommentarDTO[]>();

const loading = ref<boolean>();
const dataLoadingError = ref<boolean>();

const kommentareLoading = ref<boolean>();
const kommentareLoadingError = ref<boolean>();
const emit = defineEmits(["loadingError"]);

function getVorgangId() {
  const queryString = window.location.search;
  const urlParams = new URLSearchParams(queryString);
  const vorgangId = urlParams.get("vorgangId");

  return vorgangId;
}

const formatMarkdown = function (kommentar: KommentarDTO) {
  return marked.parse(kommentar.text);
};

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

function loadKommentare(vorgangId: string | null) {
  console.debug("Loading Kommentare...");

  if (!token.value) {
    console.debug("Skipping, because no token is known yet.");
    return;
  }
  if (!vorgangId) {
    console.debug("Skipping, because no vorgangId is specified.");
    return;
  }

  kommentareLoading.value = true;
  const service = new StammdatenService();
  service
    .getVorgangKommentare(token.value, vorgangId)
    .then((resp) => {
      if (resp.ok) {
        resp.json().then((response: KommentarDTO[]) => {
          kommentare.value = response;

          kommentareLoadingError.value = false;
        });
      } else {
        resp.text().then((errBody) => {
          kommentareLoadingError.value = true;
          emit("loadingError");
          throw Error(errBody);
        });
      }
    })
    .catch((error) => {
      kommentareLoadingError.value = true;
      emit("loadingError");
      console.debug(error);
    })
    .finally(() => {
      kommentareLoading.value = false;
    });
}

watch(
  token,
  (newToken) => {
    if (newToken) {
      const currentVorgangId = getVorgangId();
      loadVorgang(currentVorgangId);
      loadKommentare(currentVorgangId);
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

.m-textplus__content {
  padding-left: 1rem;
}

.m-accordion__section-button {
  font-size: 1.25rem;
}
</style>
