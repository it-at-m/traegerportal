import { getAPIBaseURL } from "@/util/constants";
import type KommentarDTO from "@/types/KommentarDTO.ts";


export default class StammdatenService {
  getTraeger(token: string): Promise<Response> {
    const url = getAPIBaseURL() + "/traegerportal/meintraeger";

    return fetch(url, {
      method: "GET",
      mode: "cors",
      credentials: "include",
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    });
  }

  searchEinrichtungen(token: string): Promise<Response> {
    // ignore paging for now
    const url =
      getAPIBaseURL() + "/traegerportal/meintraeger/einrichtungen?size=999";

    return fetch(url, {
      method: "GET",
      mode: "cors",
      credentials: "include",
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    });
  }

  getEinrichtung(token: string, id: string): Promise<Response> {
    const url =
      getAPIBaseURL() + "/traegerportal/meintraeger/einrichtungen/" + id;

    return fetch(url, {
      method: "GET",
      mode: "cors",
      credentials: "include",
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    });
  }

  getVorgangCount(token: string): Promise<Response> {
    const url = getAPIBaseURL() + "/traegerportal/meinevorgaenge/changedCount";

    return fetch(url, {
      method: "GET",
      mode: "cors",
      credentials: "include",
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    });
  }

  getVorgaenge(token: string): Promise<Response> {
    const url = getAPIBaseURL() + "/traegerportal/meinevorgaenge";

    return fetch(url, {
      method: "GET",
      mode: "cors",
      credentials: "include",
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    });
  }

  getVorgang(token: string, id: string): Promise<Response> {
    const url = getAPIBaseURL() + "/traegerportal/meinevorgaenge/" + id;

    return fetch(url, {
      method: "GET",
      mode: "cors",
      credentials: "include",
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    });
  }

  getVorgangKommentare(token: string, id: string): Promise<Response> {
    const url =
      getAPIBaseURL() + "/traegerportal/meinevorgaenge/" + id + "/kommentare";

    return fetch(url, {
      method: "GET",
      mode: "cors",
      credentials: "include",
      headers: {
        Authorization: "Bearer " + token,
        "Content-Type": "application/json",
      },
    });
  }

  postVorgangKommentar(
    token: string,
    vorgangId: string,
    kommentarDto: KommentarDTO,
    files: readonly File[] = [],
    signal?: AbortSignal
  ): Promise<Response> {
    const url = `${getAPIBaseURL()}/traegerportal/meinevorgaenge/${vorgangId}/kommentare`;

    const formData = new FormData();

    formData.append(
      "kommentar",
      new Blob([JSON.stringify(kommentarDto)], {
        type: "application/json",
      }),
      "kommentar.json"
    );

    for (const file of files) {
      formData.append("files", file);
    }

    return fetch(url, {
      method: "POST",
      credentials: "include",
      headers: {
        Authorization: `Bearer ${token}`,
        Accept: "application/json, application/problem+json",
      },
      body: formData,
      signal,
    });
  }
}
