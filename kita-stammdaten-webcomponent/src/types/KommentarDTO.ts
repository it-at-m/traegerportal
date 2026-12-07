export default class KommentarDTO {
  datum: Date;
  autortyp: string;
  text: string;

  constructor(datum: Date, autortyp: string, text: string) {
    this.datum = datum;
    this.autortyp = autortyp;
    this.text = text;
  }
}
