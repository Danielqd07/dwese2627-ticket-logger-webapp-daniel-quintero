# UD04-7. Spring Data

Proyecto Daniel Quintero. Se sustituyen los DAO por cinco interfaces JpaRepository. Los servicios mantienen sus transacciones y DTOs. Las listas utilizan Pageable, Page y sort. Se conserva el puerto 3308 y APP_UPLOAD_PATH.

En el repositorio Git original, antes de copiar los cambios: `git switch -c refactor-spring-data`. El ZIP no incluye el historial Git.

Arranque: `sudo docker compose up -d`, `./mvnw clean install`, `./mvnw spring-boot:run`.
