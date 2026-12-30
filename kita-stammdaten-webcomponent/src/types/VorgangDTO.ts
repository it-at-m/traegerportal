import type FallbearbeitungEinrichtungDTO from "@/types/FallbearbeitungEinrichtungDTO.ts";
import type FallbearbeitungTraegerDTO from "@/types/FallbearbeitungTraegerDTO.ts";

import type AdresseDTO from "./AdresseDTO";
import type KontaktdatenDTO from "./KontaktdatenDTO";
import type { VorgangsstatusDTO } from "./VorgaengeDTO";

import VorgaengeDTO from "./VorgaengeDTO";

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

  constructor(
    name: string,
    traegerform: string,
    adresse: AdresseDTO,
    kontaktdaten: KontaktdatenDTO
  ) {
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

export abstract class VorgangDTO extends VorgaengeDTO {
  abstract readonly formularPayload:
    | AnsprechpartnerAenderungenDTO
    | EinrichtungAenderungenDTO
    | TraegerAenderungenDTO;

  protected constructor(
    aktenzeichen: string,
    traeger: FallbearbeitungTraegerDTO,
    einrichtung: FallbearbeitungEinrichtungDTO,
    vorgangsart: string,
    status: VorgangsstatusDTO,
    letzteAenderung: Date,
    changedSinceLastExternalRead: boolean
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
  }
}

export function createVorgangDTO(data: VorgangDTO): VorgaengeDTO {
  const letzteAenderung = new Date(data.letzteAenderung);

  switch (data.vorgangsart) {
    case "EINRICHTUNG_AENDERN":
      return new VorgangEinrichtungAendernDTO(
        data.aktenzeichen,
        data.traeger,
        data.einrichtung,
        data.status,
        letzteAenderung,
        data.changedSinceLastExternalRead,
        data.formularPayload as EinrichtungAenderungenDTO
      );

    case "TRAEGER_AENDERN":
      return new VorgangTraegerAendernDTO(
        data.aktenzeichen,
        data.traeger,
        data.einrichtung,
        data.status,
        letzteAenderung,
        data.changedSinceLastExternalRead,
        data.formularPayload as TraegerAenderungenDTO
      );

    case "TRAEGERANSPRECHPARTNER":
      return new VorgangTraegeransprechpartnerAendernDTO(
        data.aktenzeichen,
        data.traeger,
        data.einrichtung,
        data.status,
        letzteAenderung,
        data.changedSinceLastExternalRead,
        data.formularPayload as AnsprechpartnerAenderungenDTO
      );

    default:
      throw new Error(`Unknown vorgangsart: ${data.vorgangsart}`);
  }
}

export class VorgangEinrichtungAendernDTO extends VorgangDTO {
  // `vorgangsart` is set by VorgaengeDTO at runtime.
  // `declare` only tells TypeScript its more specific type.
  declare vorgangsart: "EINRICHTUNG_AENDERN";

  constructor(
    aktenzeichen: string,
    traeger: FallbearbeitungTraegerDTO,
    einrichtung: FallbearbeitungEinrichtungDTO,
    status: VorgangsstatusDTO,
    letzteAenderung: Date,
    changedSinceLastExternalRead: boolean,
    public readonly formularPayload: EinrichtungAenderungenDTO
  ) {
    super(
      aktenzeichen,
      traeger,
      einrichtung,
      "EINRICHTUNG_AENDERN",
      status,
      letzteAenderung,
      changedSinceLastExternalRead
    );
  }
}

export class VorgangTraegerAendernDTO extends VorgangDTO {
  declare vorgangsart: "TRAEGER_AENDERN";

  constructor(
    aktenzeichen: string,
    traeger: FallbearbeitungTraegerDTO,
    einrichtung: FallbearbeitungEinrichtungDTO,
    status: VorgangsstatusDTO,
    letzteAenderung: Date,
    changedSinceLastExternalRead: boolean,
    public readonly formularPayload: TraegerAenderungenDTO
  ) {
    super(
      aktenzeichen,
      traeger,
      einrichtung,
      "TRAEGER_AENDERN",
      status,
      letzteAenderung,
      changedSinceLastExternalRead
    );
  }
}

export class VorgangTraegeransprechpartnerAendernDTO extends VorgangDTO {
  declare vorgangsart: "TRAEGERANSPRECHPARTNER";

  constructor(
    aktenzeichen: string,
    traeger: FallbearbeitungTraegerDTO,
    einrichtung: FallbearbeitungEinrichtungDTO,
    status: VorgangsstatusDTO,
    letzteAenderung: Date,
    changedSinceLastExternalRead: boolean,
    public readonly formularPayload: AnsprechpartnerAenderungenDTO
  ) {
    super(
      aktenzeichen,
      traeger,
      einrichtung,
      "TRAEGERANSPRECHPARTNER",
      status,
      letzteAenderung,
      changedSinceLastExternalRead
    );
  }
}
