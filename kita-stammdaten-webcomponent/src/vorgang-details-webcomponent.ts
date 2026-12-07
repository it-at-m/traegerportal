import { defineCustomElement } from "vue";

import VorgangDetailsVueComponent from "@/vorgang-details.ce.vue";

// convert into custom element constructor
const VorgangDetailsWebcomponent = defineCustomElement(
  VorgangDetailsVueComponent
);

// register
customElements.define("vorgang-details", VorgangDetailsWebcomponent);
