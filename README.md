# Sistema de Consultas Vehiculares

## Descripción

Aplicación web desarrollada mediante una arquitectura de microservicios,
que permite consultar información tributaria y vehicular de Ecuador
utilizando servicios externos del SRI, ANT y AMT.

El sistema cuenta con una interfaz desarrollada en Angular, un backend
en Java con Spring Boot y almacenamiento en caché mediante Upstash Redis Cloud.

## Objetivo

Desarrollar una aplicación que permita integrar diferentes servicios
de consulta, aplicando una arquitectura de microservicios y mecanismos
de almacenamiento en caché para mejorar la disponibilidad de la información.

## Tecnologías utilizadas

- Java
- Spring Boot
- Maven
- Angular
- TypeScript
- HTML y CSS
- Node.js
- Upstash Redis Cloud
- API REST
- Git y GitHub
- IntelliJ IDEA
- IcePanel

## Arquitectura del sistema

El sistema está compuesto por tres microservicios independientes
y una aplicación frontend.

| Componente | Puerto | Funcionalidad |
|---|---|---|
| Contribuyentes | 8081 | Consulta y validación de RUC |
| Vehículos | 8082 | Consulta de placa y matrícula |
| Licencias | 8083 | Consultas ANT, AMT y caché |
| Frontend | 4200 | Interfaz de usuario Angular |
| Upstash Redis | Cloud | Almacenamiento temporal |

## Estructura del proyecto

```text
Uso_API_Paredes/
├── contribuyentes/
├── Vehiculos/
├── Licencias/
├── frontend/
├── .gitignore
└── README.md
```

## Funcionalidades

### Microservicio de contribuyentes

- Consulta de RUC mediante servicios del SRI.
- Verificación de existencia del contribuyente.
- Identificación de personas naturales.
- Visualización de información tributaria.
- Validación de correo electrónico y formato del RUC
  desde el frontend.

### Microservicio de vehículos

- Verificación de existencia de la placa.
- Consulta de características del vehículo.
- Consulta de valores de matrícula.
- Manejo de errores del servicio externo.

### Microservicio de licencias y tránsito

- Consulta de información de la ANT mediante cédula.
- Validación del formato de cédula.
- Importación manual de respuestas JSON de la AMT.
- Almacenamiento de información en Upstash Redis.
- Recuperación de información mediante un identificador.
- Manejo de errores e indisponibilidad.

## Almacenamiento en caché

Se utiliza Upstash Redis Cloud como sistema de almacenamiento
temporal mediante su API REST sobre HTTPS.

Se implementó una demostración del patrón Cache-Aside:

1. Se consulta si existe información en caché.
2. Si no existe, se generan datos de demostración.
3. Se almacena la información en Redis.
4. Las consultas posteriores recuperan los datos almacenados.

También se implementó el almacenamiento y recuperación de
respuestas importadas de la AMT.

Los registros almacenados tienen un tiempo de expiración
de 3600 segundos.

## Endpoints principales

| Método | Endpoint | Puerto |
|---|---|---|
| GET | /api/contribuyentes/datos/{ruc} | 8081 |
| GET | /api/vehiculos/datos/{placa} | 8082 |
| GET | /api/vehiculos/matricula/{codigo} | 8082 |
| GET | /api/licencias/consulta/{cedula} | 8083 |
| POST | /api/amt/procesar | 8083 |
| GET | /api/amt/consulta/{idConsulta} | 8083 |
| GET | /api/redis/prueba | 8083 |
| GET | /api/cache/consulta | 8083 |

## Requisitos de instalación

- JDK compatible con la versión indicada en los archivos pom.xml.
- Node.js 24.
- npm.
- Git.
- Cuenta de Upstash Redis.
- Conexión a Internet.

## Configuración de Upstash Redis

Crear un archivo llamado `redis-local.properties` en la carpeta
principal del proyecto con las siguientes propiedades:

```properties
upstash.url=URL_REST_DE_UPSTASH
upstash.token=TOKEN_REST_DE_UPSTASH
```

Modificar la propiedad `spring.config.import` del archivo
`application.properties` del microservicio Licencias para que
apunte a la ubicación local de `redis-local.properties`.

Por seguridad, las credenciales reales no se incluyen en GitHub.

## Instrucciones de ejecución

Clonar el repositorio:

```bash
git clone https://github.com/adrffr23/Uso_API_Paredes.git
cd Uso_API_Paredes
```

Ejecutar cada componente en una terminal independiente.

### Contribuyentes

```powershell
cd contribuyentes
.\mvnw.cmd spring-boot:run
```

### Vehículos

```powershell
cd Vehiculos
.\mvnw.cmd spring-boot:run
```

### Licencias

```powershell
cd Licencias
.\mvnw.cmd spring-boot:run
```

### Frontend Angular

```powershell
cd frontend
npm install
npm start -- --proxy-config proxy.conf.json
```

Abrir la aplicación en:

http://localhost:4200

## Pruebas realizadas

| Prueba | Resultado |
|---|---|
| Consulta de RUC | Exitosa |
| Identificación de persona natural | Exitosa |
| Consulta de vehículo | Exitosa |
| Consulta de matrícula | Exitosa |
| Conexión con Upstash Redis | Exitosa |
| Escritura en caché | Exitosa |
| Lectura desde caché | Exitosa |
| Cache Miss con datos simulados | Exitosa |
| Cache Hit con datos simulados | Exitosa |
| Almacenamiento AMT con datos de prueba | Exitosa |
| Recuperación AMT desde caché | Exitosa |
| Integración del frontend Angular | Exitosa |

## Limitaciones

- Las consultas externas dependen de la disponibilidad de los
  servicios gubernamentales.
- La consulta de puntos de licencia de la ANT no pudo verificarse
  completamente debido a la indisponibilidad del servicio externo.
- La AMT utiliza mecanismos de protección mediante reCAPTCHA,
  por lo que se implementó la importación manual de respuestas.
- La demostración de Cache-Aside utiliza datos ficticios.
- El almacenamiento AMT requiere completar la validación de
  respuestas en el backend.
- La aplicación está destinada a fines académicos.

## Seguridad

- Las credenciales de Upstash se almacenan fuera del código fuente.
- Se utiliza HTTPS para la comunicación con Redis Cloud.
- Se emplea un archivo .gitignore para proteger archivos privados.
- Se implementan validaciones de entrada y manejo de excepciones.

## Diagramas de arquitectura C4

La arquitectura del sistema será documentada mediante IcePanel:

- Nivel 1: Diagrama de contexto.
- Nivel 2: Diagrama de contenedores.
- Nivel 3: Diagrama de componentes.

Enlace de IcePanel: Pendiente de incorporar.

## Autor

Adrian Paredes

Proyecto académico de integración de servicios API REST
mediante una arquitectura de microservicios.
