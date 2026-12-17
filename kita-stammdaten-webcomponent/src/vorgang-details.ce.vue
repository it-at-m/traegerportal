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
                <div v-html="formatMarkdown(kommentar)" />
                <p v-if="hasDokumente(kommentar)">
                  <span
                    v-for="(dokument, dokIndex) in kommentar.dokumente"
                    :key="dokIndex"
                    class="kommentar-dokument"
                  >
                    <muc-icon icon="file" /> {{ dokument.fileName }}
                  </span>
                </p>
              </template>
            </muc-accordion-item>
          </template>
        </muc-accordion>

        <h2 id="nachricht-headline">Neue Nachricht</h2>
        <div class="message-container">
          <div class="message-container-section">
            <muc-text-area
              id="nachricht-content-text-area"
              v-model="formText"
              label="Ihre Nachricht"
              :maxlength="formValidationTextMaxLengthCharacters"
              placeholder="Nachricht schreiben..."
              :rows="10"
              required
            />
            <div>
              <small> Zur Formatierung kann Markdown verwendet werden. </small>
            </div>
            <div
              v-for="(message, index) in formValidationMessagesText"
              :key="index"
            >
              <p class="m-error-message">
                <muc-icon icon="alert-filled" />
                {{ message }}
              </p>
            </div>
          </div>
          <div class="message-container-section">
            <muc-file-dropzone
              id="nachricht-content-file-dropzone"
              label="Ihre Dokumente"
              button-text="Dokumente hochladen"
              :additional-information="`Maximal ${formValidationFilesMaxCount} Dokumente mit insgesamt ${formValidationFilesMaxTotalFileSizeMb} MB in den Formaten ${[...formValidationFilesTypes.values()].join(', ')}`"
              :multiple="false"
              file
              @files="formFileAdd"
            />
            <div
              v-for="(message, index) in formValidationMessagesFiles"
              :key="index"
            >
              <p class="m-error-message">
                <muc-icon icon="alert-filled" />
                {{ message }}
              </p>
            </div>
            <div
              v-for="(file, index) in formFiles"
              :key="index"
            >
              <muc-button
                variant="ghost"
                @click="formFileRemove(index)"
              >
                <muc-icon icon="file" /> {{ file.name }} entfernen
              </muc-button>
            </div>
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
              @click="formSend"
            >
              Absenden
              <muc-icon icon="arrow-right" />
            </muc-button>
            <muc-button
              id="nachricht-zuruecksetzen-button"
              class="link-button"
              variant="ghost"
              @click="formClear"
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

const vorgang = ref<VorgangDTO>();
const kommentare = ref<KommentarDTO[]>();

/** loading flags and error events **/
const loading = ref<boolean>();
const dataLoadingError = ref<boolean>();

const kommentareLoading = ref<boolean>();
const kommentareLoadingError = ref<boolean>();

const kommentarSending = ref<boolean>();
const kommentarSendingError = ref<boolean>();

const emit = defineEmits(["loadingError"]);

/** common functions **/
function getVorgangId() {
  const queryString = window.location.search;
  const urlParams = new URLSearchParams(queryString);
  const vorgangId = urlParams.get("vorgangId");

  return vorgangId;
}

const formatMarkdown = function (kommentar: KommentarDTO) {
  return marked.parse(kommentar.text);
};

function hasDokumente(kommentar: KommentarDTO) {
  return (kommentar?.dokumente?.length ?? 0) > 0;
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

/** Upload Form **/
const formValidationTextMaxLengthCharacters = 2000;

const formValidationFilesMaxTotalFileSizeMb = 25;
const formValidationFilesMaxCount = 5;
const formValidationFilesTypes = new Map([
  ["application/pdf", "pdf"],
  ["application/msword", "doc"],
  ["image/jpeg", "jpg"],
  ["image/png", "png"],
  ["application/vnd.ms-excel", "xls"],
  ["application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xlsx"],
  [
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
    "docx",
  ],
]);

const formValidationMessagesText = ref<string[]>([]);
const formValidationMessagesFiles = ref<string[]>([]);

const formText = ref<string>("");
const formFiles = ref<File[]>([]);

function formSendingErrorClear() {
  kommentarSendingError.value = false;
}

function formFileAdd(selectedFiles: File[]) {
  formFiles.value.push(...selectedFiles);
  formValidateFiles();
}

function formFileRemove(index: number) {
  formFiles.value.splice(index, 1);
  formValidateFiles();
}

function formTextClear() {
  formText.value = "";
}

function formFilesClear() {
  formFiles.value = [];
}
function formClear() {
  formTextClear();
  formFilesClear();
  formValidationClear();
}

function formValidationClear() {
  formValidationTextClear();
  formValidationFilesClear();
}

function formValidationTextClear() {
  formValidationMessagesText.value = [];
}

function formValidationFilesClear() {
  formValidationMessagesFiles.value = [];
}

function formValidateText() {
  formValidationTextClear();

  if (!formText.value) {
    formValidationMessagesText.value.push(
      "Bitte tragen Sie Ihre Nachricht ein."
    );
  }
  if (formText.value.length > 10) {
    formValidationMessagesText.value.push(
      "Bitte tragen Sie Ihre Nachricht ein."
    );
  }
  return formValidationMessagesText.value.length == 0;
}

function formValidateFiles() {
  formValidationFilesClear();

  if (formFiles.value && formFiles.value.length > formValidationFilesMaxCount) {
    formValidationMessagesFiles.value.push(
      `Mehr als ${formValidationFilesMaxCount} Dokumente angehängt.`
    );
  }
  if (
    formFiles.value &&
    formFiles.value.reduce((sum, file) => sum + file.size, 0) >
      formValidationFilesMaxTotalFileSizeMb * 1024 * 1024
  ) {
    formValidationMessagesFiles.value.push(
      `Die Gesamtgröße der Dokumente überschreitet ${formValidationFilesMaxTotalFileSizeMb} MB.`
    );
  }
  if (
    formFiles.value?.some((file) => !formValidationFilesTypes.has(file.type))
  ) {
    formValidationMessagesFiles.value.push(
      "Ein nicht unterstützter Dateityp wurde angehängt."
    );
  }

  return formValidationMessagesFiles.value.length == 0;
}

function formValidate() {
  return formValidateText() && formValidateFiles();
}

function formSend() {
  formSendingErrorClear();

  if (!formValidate()) {
    return;
  }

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
  if (!formText.value) {
    console.debug("Skipping, because no Kommentar is specified.");
    return;
  }
  if (!authorTypEnum) {
    console.debug("Skipping, because no AuthorCategroy is specified.");
    return;
  }

  formValidationClear();
  if (!formValidate()) {
    return;
  }

  kommentarSending.value = true;
  const service = new StammdatenService();
  service
    .postVorgangKommentar(
      token.value,
      currentVorgangId,
      new KommentarWriteDTO(authorTypEnum, formText.value),
      formFiles.value
    )
    .then((resp) => {
      if (resp.ok) {
        formClear();
        loadKommentare(currentVorgangId);
      } else {
        resp.text().then((errBody) => {
          kommentarSendingError.value = true;
          console.debug(errBody);
        });
      }
    })
    .catch((error) => {
      kommentarSendingError.value = true;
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

.kommentar-dokument {
  display: block;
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
</style>
