export default class KommentarDTO {
  datum: Date;
  author: string;
  text: string;

  constructor(datum: Date, author: string, text: string) {
    this.datum = datum;
    this.author = author;
    this.text = text;
  }
}
