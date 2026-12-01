import type FallbearbeitungEinrichtungDTO from "@/types/FallbearbeitungEinrichtungDTO.ts";
import type FallbearbeitungTraegerDTO from "@/types/FallbearbeitungTraegerDTO.ts";

import type { VorgangsstatusDTO } from "./VorgaengeDTO";

import VorgaengeDTO from "./VorgaengeDTO";

export default class VorgangDTO extends VorgaengeDTO {
  // TODO: später richtige Werte einsetzen
  payload: object;

  constructor(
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
    this.payload = {};
  }
}
