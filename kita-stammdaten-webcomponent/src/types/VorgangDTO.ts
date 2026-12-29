import type FallbearbeitungEinrichtungDTO from "@/types/FallbearbeitungEinrichtungDTO.ts";
import type FallbearbeitungTraegerDTO from "@/types/FallbearbeitungTraegerDTO.ts";

import type KontaktdatenDTO from "./KontaktdatenDTO";
import type { VorgangsstatusDTO } from "./VorgaengeDTO";

import VorgaengeDTO from "./VorgaengeDTO";
import type AdresseDTO from "./AdresseDTO";

export class EinrichtungAenderungenDTO {
  name: string;
  kontaktdaten: KontaktdatenDTO;

  constructor(name: string, kontaktdaten: KontaktdatenDTO) {
    this.name = name;
    this.kontaktdaten = kontaktdaten;
  }
}

export class TraegerAenderungenDTO {
  name: string;
  traegerform: string;
  adresse: AdresseDTO;
  kontaktdaten: KontaktdatenDTO;

  constructor(name: string,
    traegerform: string,
    adresse: AdresseDTO,
    kontaktdaten: KontaktdatenDTO) {
    this.name = name;
    this.traegerform = traegerform;
    this.adresse = adresse;
    this.kontaktdaten = kontaktdaten;
  }
}

export class AnsprechpartnerAenderungenDTO {
  anrede: string;
  nachname: string;
  vorname: string;
  telefon: string;
  email: string;
  rollen: string[];
  bemerkung: string;

  constructor(
    anrede: string,
    nachname: string,
    vorname: string,
    telefon: string,
    email: string,
    rollen: string[],
    bemerkung: string
  ) {
    this.anrede = anrede;
    this.nachname = nachname;
    this.vorname = vorname;
    this.telefon = telefon;
    this.email = email;
    this.rollen = rollen;
    this.bemerkung = bemerkung;
  }
}

export default class VorgangDTO extends VorgaengeDTO {
  traegerAendernPayload?: TraegerAenderungenDTO;
  einrichtungAendernPayload?: EinrichtungAenderungenDTO;
  ansprechpartnerAendernPayload?: AnsprechpartnerAenderungenDTO;

  constructor(
    aktenzeichen: string,
    traeger: FallbearbeitungTraegerDTO,
    einrichtung: FallbearbeitungEinrichtungDTO,
    vorgangsart: string,
    status: VorgangsstatusDTO,
    letzteAenderung: Date,
    changedSinceLastExternalRead: boolean,
    traegerAendernPayload: TraegerAenderungenDTO,
    einrichtungAendernPayload: EinrichtungAenderungenDTO,
    ansprechpartnerAendernPayload: AnsprechpartnerAenderungenDTO
  ) {
    super(
      aktenzeichen,
      traeger,
      einrichtung,
      vorgangsart,
      status,
      letzteAenderung,
      changedSinceLastExternalRead
    );
    this.traegerAendernPayload = traegerAendernPayload;
    this.einrichtungAendernPayload = einrichtungAendernPayload;
    this.ansprechpartnerAendernPayload = ansprechpartnerAendernPayload;
  }
}
