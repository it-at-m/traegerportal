import { fileURLToPath, URL } from "node:url";

import vue from "@vitejs/plugin-vue";
import { defineConfig } from "vite";
import vueDevTools from "vite-plugin-vue-devtools";

// https://vitejs.dev/config/
export default defineConfig(({ mode }) => {
  const isDevelopment = mode === "development";
  return {
    plugins: [
      vue({
        features: {
          customElement: true,
          optionsAPI: isDevelopment,
        },
      }),
      vueDevTools(),
    ],
    server: {
      port: 8082,
      proxy: {
        "/traegerportal/meintraeger": "http://localhost:8083",
        "/traegerportal/meinevorgaenge": "http://localhost:8083",
        "/actuator": "http://localhost:8083",
        "/clients": "http://localhost:8083",
      },
    },
    resolve: {
      dedupe: ["vue"],
      alias: {
        "@": fileURLToPath(new URL("./src", import.meta.url)),
      },
    },
    build: {
      manifest: true, // required for post build logic in 'processes' folder
      rolldownOptions: {
        input: {
          "traeger-overview": "./src/traeger-overview-webcomponent.ts",
          "einrichtung-overview": "./src/einrichtung-overview-webcomponent.ts",
          "stammdaten-overview": "./src/stammdaten-overview-webcomponent.ts",
          "traeger-details": "./src/traeger-details-webcomponent.ts",
          "einrichtung-details": "./src/einrichtung-details-webcomponent.ts",
          "vorgang-overview": "./src/vorgang-overview-webcomponent.ts",
          "vorgang-list": "./src/vorgang-list-webcomponent.ts",
          "vorgang-details": "./src/vorgang-details-webcomponent.ts",
        },
        output: {
          entryFileNames: "entry-[name]-[hash].js",
          dir: "dist/src",
        },
      },
    },
  };
});
