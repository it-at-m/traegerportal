export default class KommentarWriteDTO {
  autortyp: string;
  text: string;

  constructor(autortyp: string, text: string) {
    this.autortyp = autortyp;
    this.text = text;
  }
}
