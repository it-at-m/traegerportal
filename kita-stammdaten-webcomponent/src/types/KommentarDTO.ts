import type DokumentDTO from "@/types/DokumentDTO.ts";

export default class KommentarDTO {
  datum: Date;
  author: string;
  text: string;
  dokumente?: DokumentDTO[];

  constructor(
    datum: Date,
    author: string,
    text: string,
    dokumente: DokumentDTO[]
  ) {
    this.datum = datum;
    this.author = author;
    this.text = text;
    this.dokumente = dokumente;
  }
}
