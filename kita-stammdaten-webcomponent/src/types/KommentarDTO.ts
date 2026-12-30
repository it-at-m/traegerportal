import type DokumentDTO from "@/types/DokumentDTO.ts";

export default class KommentarDTO {
  datum: Date;
  autortyp: string;
  text: string;
  dokumente?: DokumentDTO[];

  constructor(
    datum: Date,
    author: string,
    text: string,
    dokumente?: DokumentDTO[]
  ) {
    this.datum = datum;
    this.autortyp = autortyp;
    this.text = text;
    this.dokumente = dokumente;
  }
}
