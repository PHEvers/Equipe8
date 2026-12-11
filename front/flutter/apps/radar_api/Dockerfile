# Imagem da API do Radar (Dart/Shelf).
#
# O contexto do build é a pasta flutter/ (raiz deste monorepo), porque a API
# depende de packages/radar_core:
#   docker build -f apps/radar_api/Dockerfile -t radar-api .
#
# Configuração só por variáveis de ambiente (veja apps/radar_api/.env.example).
# Dados (radar.json e usuarios.xlsx) ficam em /app/data — monte um volume aí.

# ---- 1) Compila um executável nativo
FROM dart:stable AS build
WORKDIR /src
COPY packages/radar_core/pubspec.* packages/radar_core/
COPY apps/radar_api/pubspec.* apps/radar_api/
RUN cd apps/radar_api && dart pub get
COPY packages/radar_core packages/radar_core
COPY apps/radar_api apps/radar_api
RUN cd apps/radar_api && dart pub get --offline \
    && mkdir -p /out \
    && dart compile exe bin/server.dart -o /out/radar_api

# ---- 2) Imagem final mínima (só o binário e as libs de sistema)
FROM scratch
COPY --from=build /runtime/ /
COPY --from=build /out/radar_api /app/radar_api
WORKDIR /app
ENV PORT=8080
EXPOSE 8080
VOLUME ["/app/data"]
ENTRYPOINT ["/app/radar_api"]
