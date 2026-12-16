# Rental-Market

Trabajo de Fin de Grado: **Planificación inteligente de compras para reducir costes en precios y distancias**.

El proyecto reúne un crawler de productos, una aplicación web con MariaDB y algoritmos de planificación de compras y rutas.

## Contenido del repositorio

```text
TFG/
├── bd_dumps/       Copias SQL de la base de datos
├── crawler/        Crawler Java: código fuente y clases compiladas
└── node_mariadb/   Aplicación web, API, algoritmos y pruebas
```

En `node_mariadb/`:

- `src/`: servidor Express, acceso a MariaDB y lógica de la aplicación.
- `public/`: páginas, estilos, recursos y algoritmos de planificación.
- `test/`: pruebas automatizadas del backend.
- `package.json` y `package-lock.json`: dependencias y scripts de Node.js.
- `.env.example`: plantilla de configuración sin credenciales.

## Requisitos

- Node.js y npm para la aplicación web.
- MariaDB y una base de datos restaurada a partir de uno de los archivos de `bd_dumps/`.
- Python con `mysql-connector-python` para ejecutar los algoritmos Python.
- JDK, Selenium, Jsoup y el controlador JDBC de MariaDB para compilar o ejecutar el crawler Java. El repositorio no incluye un descriptor Maven o Gradle.

## Preparar la aplicación web

Desde PowerShell, en la raíz del repositorio:

```powershell
Set-Location .\node_mariadb
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
npm ci
```

Edita el archivo `.env` dentro de `node_mariadb/` y configura los valores que necesites:

| Variable | Uso |
| --- | --- |
| `DB_HOST`, `DB_USER`, `DB_PASSWORD`, `DB_NAME` | Conexión del backend y los algoritmos Python a MariaDB |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexión JDBC del crawler y del algoritmo Java |
| `SECRET_KEY` | Firma de los tokens de sesión |
| `EMAIL` y variables `GOOGLE_*` | Envío de correos de recuperación de contraseña |

`DB_URL` debe tener el formato JDBC correspondiente a tu servidor MariaDB, por ejemplo `jdbc:mariadb://localhost:3306/nombre_base`. Restaura en MariaDB el dump que quieras utilizar y haz que `DB_NAME` coincida con la base de datos restaurada.

El servidor escucha actualmente en el puerto `3000`. Arráncalo desde `node_mariadb/`:

```powershell
npm start
```

Después abre <http://localhost:3000>.

Para habilitar la búsqueda de direcciones, crea la configuración local de Mapbox a partir de la plantilla:

```powershell
Copy-Item .\public\js\mapbox-config.example.js .\public\js\mapbox-config.js
```

Edita `public/js/mapbox-config.js` y añade un token público de Mapbox restringido para el uso previsto. La configuración local está excluida de Git.

## Crawler y algoritmos

- El punto de entrada del crawler Java es `crawler/src/App.java`. Para ejecutarlo fuera de un IDE, añade al classpath Selenium, Jsoup y el controlador JDBC de MariaDB. El crawler lee `DB_URL`, `DB_USER` y `DB_PASSWORD` del entorno del proceso.
- Los algoritmos Python están en `node_mariadb/public/voraz/`. Leen `DB_HOST`, `DB_USER`, `DB_PASSWORD` y `DB_NAME` del entorno. Si se ejecutan como procesos hijos del servidor Node, heredan las variables cargadas por la aplicación.
- `node_mariadb/public/voraz/alg_voraz.java` usa el algoritmo Java y sus dependencias externas deben añadirse al classpath.

## Pruebas

Desde `node_mariadb/`:

```powershell
npm test
```

## Seguridad

- No subas `.env`, `node_mariadb/public/js/mapbox-config.js` ni contraseñas o tokens.
- `.env.example` y `mapbox-config.example.js` contienen solo nombres de variables y valores vacíos de ejemplo.
- En el navegador usa únicamente tokens públicos de Mapbox (`pk…`) con las restricciones adecuadas. No uses tokens secretos (`sk…`) en código cliente.
- Los archivos `node_modules/` se regeneran con `npm ci` y no se versionan.

## Datos de ejemplo

Los volcados SQL de `bd_dumps/` pueden contener datos de prueba. Antes de compartirlos o sustituirlos, comprueba que no incluyan datos personales reales ni credenciales.

## Licencia y marca

### Licencia MIT

El código original de este proyecto se distribuye bajo la licencia [MIT](LICENSE), una licencia de código abierto y uso gratuito.

La licencia permite usar, copiar, modificar, distribuir, sublicenciar y vender el software, también con fines comerciales.

Al distribuir copias o partes sustanciales del software, se deben incluir el aviso de copyright y el texto de la licencia MIT. La licencia no obliga a publicar el código de las modificaciones.

El software se proporciona tal cual, sin garantías. Consulta [LICENSE](LICENSE) para conocer las condiciones completas y la limitación de responsabilidad. Las dependencias y los materiales de terceros conservan sus propias licencias.

### Nombre y logotipos

La licencia MIT del código no concede derechos de marca sobre el nombre «Rental Market» ni sobre los logotipos del proyecto. Consulta la [política de marca](TRADEMARK.md) para conocer las pautas de uso.

Esta política no acredita un registro de marca. El registro, si procede, requiere una solicitud independiente ante la oficina correspondiente.
