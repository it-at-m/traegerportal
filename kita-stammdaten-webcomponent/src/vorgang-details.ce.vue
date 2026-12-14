<!-- eslint-disable vue/no-v-html -->
<template>
  <!-- eslint-disable-next-line vue/no-v-html -->
  <div v-html="mucIconsSprite" />
  <!-- eslint-disable-next-line vue/no-v-html -->
  <div v-html="customIconsSprite" />
  <div v-if="loggedIn">
    <muc-spinner
      v-if="loading"
      size="200px"
      text="Lade Vorgang ..."
    />
    <muc-callout
      v-else-if="dataLoadingError"
      type="error"
      class="container"
    >
      <template #content>
        <p>Der Vorgang kann derzeit nicht geladen werden.</p>
      </template>
    </muc-callout>
    <traegerportal-page
      v-else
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
                <div class="kommentar-content-container">
                  <div v-html="formatMarkdown(kommentar)" />
                  <div
                    v-if="kommentar?.dokumente?.length"
                    class="kommentar-content-dokumente"
                  >
                    <span><strong>Dokument(e):</strong></span>
                    <span
                      v-for="(dokument, dokIndex) in kommentar.dokumente"
                      :key="dokIndex"
                    >
                      <code>{{ dokument.fileName }}</code>
                    </span>
                  </div>
                </div>
              </template>
            </muc-accordion-item>
          </template>
        </muc-accordion>

        <h2 id="nachricht-headline">Neue Nachricht</h2>
        <div class="message-container">
          <div class="message-container-section">
            <muc-text-area
              id="nachricht-content-text-area"
              v-model="formKommentar"
              label="Ihre Nachricht"
              :maxlength="maxMessageLengthCharacters"
              placeholder="Nachricht schreiben..."
              :error-msg="nachrichtValidationMessage"
              :rows="10"
              required
            />
            <div>
              <small> Zur Formatierung kann Markdown verwendet werden. </small>
            </div>
          </div>
          <div class="message-container-section">
            <muc-file-dropzone
              id="nachricht-content-file-dropzone"
              label="Ihre Dokumente"
              button-text="Dokumente hochladen"
              :additional-information="`Maximale Dateigröße: ${maxFileSizeMb} MB pro Datei, ${maxTotalFileSizeMb} MB insgesamt`"
              :max-file-size="maxFileSizeMb"
              :max-file-size-warning="`Eine Datei überschreitet die maximale Größe von ${maxFileSizeMb} MB.`"
              :max-total-file-size="maxTotalFileSizeMb"
              :max-total-file-size-warning="`Die Dateien überschreiten die Gesamtgröße von ${maxTotalFileSizeMb} MB.`"
              :multiple="true"
              file
              @files="handleFiles"
              @warning="clearFiles"
            />
          </div>
          <muc-divider />
          <div>
            <small>
              Nach dem Absenden können Sie Ihre Nachricht nicht mehr bearbeiten
              oder löschen.
            </small>
          </div>
          <div class="flex-container">
            <muc-button
              id="nachricht-absenden-button"
              class="link-button"
              @click="sendKommentar"
            >
              Absenden
              <muc-icon icon="arrow-right" />
            </muc-button>
            <muc-button
              id="nachricht-zuruecksetzen-button"
              class="link-button"
              variant="ghost"
              @click="clearUploadForm"
            >
              Zurücksetzen
            </muc-button>
          </div>
          <muc-callout
            v-if="kommentarSendingError"
            id="nachricht-senden-error-callout"
            type="error"
            class="container"
          >
            <template #content>
              <p>Ihre Nachricht kann aktuell nicht gesendet werden.</p>
            </template>
          </muc-callout>
        </div>
      </template>
    </traegerportal-page>
  </div>
  <div v-else>
    <muc-callout
      type="info"
      class="container"
    >
      <template #content>
        <p>Um diese Inhalte anzuzeigen, müssen Sie sich anmelden.</p>
      </template>
    </muc-callout>
  </div>
</template>

<script setup lang="ts">
import {
  MucAccordion,
  MucAccordionItem,
  MucButton,
  MucCallout,
  MucDivider,
  MucFileDropzone,
  MucIcon,
  MucSpinner,
  MucTextArea,
} from "@muenchen/muc-patternlab-vue";
import customIconsSprite from "@muenchen/muc-patternlab-vue/assets/icons/custom-icons.svg?raw";
import mucIconsSprite from "@muenchen/muc-patternlab-vue/assets/icons/muc-icons.svg?raw";
import { marked } from "marked";
import { ref, watch } from "vue";

import StammdatenService from "@/api/einrichtungsverwaltung/StammdatenService";
import MucLabelValueDisplay from "./components/MucLabelValueDisplay.vue";
import TraegerportalPage from "./components/TraegerportalPage.vue";
import KommentarDTO from "./types/KommentarDTO";
import KommentarWriteDTO from "./types/KommentarWriteDTO";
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

const maxMessageLengthCharacters = 2000;
const maxFileSizeMb = 5;
const maxTotalFileSizeMb = 25;

const vorgang = ref<VorgangDTO>();
const kommentare = ref<KommentarDTO[]>();
const formKommentar = ref<string>();
const formFiles = ref<File[]>();

// loading flags and error events
const loading = ref<boolean>();
const dataLoadingError = ref<boolean>();

const kommentareLoading = ref<boolean>();
const kommentareLoadingError = ref<boolean>();

const kommentarSending = ref<boolean>();
const kommentarSendingError = ref<boolean>();

const nachrichtValidationMessage = ref<string>();

const emit = defineEmits([
  "dataLoadingError",
  "loadingError",
  "kommentarSendingError",
]);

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

function handleFiles(selectedFiles: File[]) {
  formFiles.value = selectedFiles;
}

function clearFiles() {
  formFiles.value = [];
}

function clearUploadForm() {
  formKommentar.value = "";
  clearFiles();
}

function clearNachrichtValidationMessage() {
  nachrichtValidationMessage.value = undefined;
}

function clearKommentarSendingError() {
  kommentarSendingError.value = false;
}

function sendKommentar() {
  clearKommentarSendingError();
  clearNachrichtValidationMessage();

  const currentVorgangId = getVorgangId();
  const authorTypEnum = "TRAEGER";

  if (!token.value) {
    console.debug("Skipping, because no token is known yet.");
    return;
  }
  if (!currentVorgangId) {
    console.debug("Skipping, because no vorgangId is specified.");
    return;
  }
  if (!formKommentar?.value) {
    console.debug("Skipping, because no Kommentar is specified.");
    nachrichtValidationMessage.value = "Bitte tragen Sie Ihre Nachricht ein.";
    return;
  }
  if (!authorTypEnum) {
    console.debug("Skipping, because no AuthorCategroy is specified.");
    return;
  }

  kommentarSending.value = true;
  const service = new StammdatenService();
  service
    .postVorgangKommentar(
      token.value,
      currentVorgangId,
      new KommentarWriteDTO(authorTypEnum, formKommentar?.value),
      formFiles?.value
    )
    .then((resp) => {
      if (resp.ok) {
        clearUploadForm();
        loadKommentare(currentVorgangId);
      } else {
        resp.text().then((errBody) => {
          kommentarSendingError.value = true;
          emit("kommentarSendingError");
          throw Error(errBody);
        });
      }
    })
    .catch((error) => {
      kommentarSendingError.value = true;
      emit("kommentarSendingError");
      console.debug(error);
    })
    .finally(() => {
      kommentarSending.value = false;
    });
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

.message-container {
  background: #e1d7ff;
  padding: 24px 16px;
  border: 1px solid;
  border-color: #5993c0 !important;
}
.message-container-section {
  margin-bottom: 24px;
}

.kommentar-content-container code {
  background-color: rgba(128, 128, 128, 0.2);
  padding-left: 4px;
  padding-right: 4px;
  margin-left: 4px;
  margin-right: 4px;
  border-radius: 4px;
}

.kommentar-content-dokumente {
  margin-bottom: 16px;
}
</style>
