# Gestión de siniestros de automóviles — Automatización con Camunda 7

Automatización en Camunda 7 del proceso de gestión de siniestros de automóviles modelado en el taller de modelado de la asignatura *Gestión de Procesos y Servicios* (curso 2026/2027).

El proceso se ejecuta en el motor de Camunda. Las tareas automáticas se implementan como **external tasks** en Java, las decisiones con **DMN** y las tareas de usuario con **Camunda Forms**.

## Contenido del repositorio

```
src/main/
├── java/siniestros/
│   ├── Main.java                  # Arranca el cliente y suscribe los topics
│   ├── config/                    # Configuración del cliente de external tasks
│   ├── handlers/                  # Un handler por topic (tareas automáticas)
│   └── util/                      # Config (.env) y constantes/variables del proceso
└── resources/
    ├── bpmn/siniestros_ejecutable.bpmn   # Proceso ejecutable
    ├── dmn/                              # Tablas de decisión
    │   ├── cobertura.dmn
    │   ├── reparabilidad.dmn
    │   └── score_fraude.dmn
    └── forms/                            # Formularios de las tareas de usuario (.form)
```

## Resumen del proceso

Elementos de automatización destacados:

- **Gestión de errores:** error de sistema al verificar la póliza (pasa a verificación manual) y vehículo no localizable (reprogramación de la peritación).
- **Temporizadores:** recordatorio a los 7 días, archivo a los 8 días más (15 en total) y aprobación tácita de la propuesta a los 5 días.
- **Multiinstancia:** valoración médica de cada lesionado.
- **DMN:** cobertura de la póliza, reparabilidad del vehículo (coste/valor ≤ 0,75) y score de riesgo de fraude.
- **Asignación de recursos:** `candidateGroups` por departamento y `assignee` dinámico para el tramitador.

> Los mensajes del exterior (asegurado, taller) no se han modelado como eventos de mensaje, sino como tareas de usuario, para poder simular las respuestas desde Tasklist.

## Requisitos

- Java 17
- Maven 3.8 o superior
- [Camunda Platform Run 7.23.0](https://camunda.com/download/) (incluye motor, Cockpit, Tasklist y REST API)
- [Camunda Modeler](https://camunda.com/download/modeler/) (para desplegar los ficheros)
- Una cuenta de Gmail con [contraseña de aplicación](https://support.google.com/accounts/answer/185833) para el envío real de correos

## Puesta en marcha

### 1. Arrancar Camunda

Descarga y descomprime Camunda Platform Run 7.23.0 y ejecútalo:

```bash
./start.sh        # Linux / macOS
start.bat         # Windows
```

- Cockpit, Tasklist y Admin: <http://localhost:8080/camunda-welcome/index.html>
- REST API: <http://localhost:8080/engine-rest>
- Usuario por defecto: `demo` / `demo`

### 2. Crear usuarios y grupos (Admin)

El proceso asigna tareas a estos **grupos**, que deben existir en Camunda Admin:

| Grupo | Departamento |
|---|---|
| `tramitacion` | Tramitación |
| `antifraude` | Antifraude |
| `peritacion` | Peritación |
| `serviciosMedicos` | Servicios médicos |
| `pagos` | Pagos |
| `asesoriaJuridica` | Asesoría jurídica |

Además, el formulario *Asignar tramitador* ofrece los usuarios **`tramitacion1`** y **`tramitacion2`**, que deben existir y pertenecer al grupo `tramitacion`. Para la demo basta con añadir el usuario `demo` a todos los grupos.

### 3. Desplegar el proceso

En Camunda Modeler, abre `src/main/resources/bpmn/siniestros_ejecutable.bpmn` y pulsa **Deploy**. Añade en el mismo despliegue (*Additional files*):

- los 3 ficheros de `src/main/resources/dmn/`
- los 22 ficheros de `src/main/resources/forms/`

Los formularios se enlazan por `formRef` con binding `latest`, así que deben estar desplegados antes de crear instancias.

### 4. Configurar el cliente Java

Copia `.env.example` a `.env` y rellénalo:

```env
CAMUNDA_REST_URL=http://localhost:8080/engine-rest
MAIL_REMITENTE=tu_cuenta@gmail.com
MAIL_PASSWORD=contraseña_de_aplicación_de_gmail
```

El fichero `.env` está en `.gitignore` y **no debe subirse al repositorio**.

### 5. Arrancar los workers

Ejecutar `siniestros.Main` como JavaApplication desde el IDE. Debe aparecer `Camunda iniciado de forma correcta`.

### 6. Iniciar un siniestro

En Tasklist pulsa **Start process → Gestión de siniestros de automóviles** y rellena el formulario inicial.

## Topics de external tasks

| Topic | Handler | Funcionalidad |
|---|---|---|
| `registrar-siniestro` | `RegistrarSiniestroHandler` | Valida y registra el siniestro; fija los plazos de los temporizadores |
| `verificar-cobertura` | `VerificarCoberturaHandler` | Simula la consulta a la base de datos de pólizas |
| `asignar-perito` | `AsignarPeritoHandler` | Asigna un perito |
| `procesar-peritacion` | `ProcesarPeritacionHandler` | Lanza el error BPMN si el vehículo no se localiza |
| `calcular-propuesta` | `CalcularPropuestaHandler` | Suma daños materiales y personales |
| `perdida-total` | `PerdidaTotalHandler` | Calcula la indemnización por pérdida total |
| `indemnizar-asegurado` | `IndemnizarAseguradoHandler` | Abona la indemnización al asegurado |
| `pagar-factura` | `PagarFacturaHandler` | Liquida la factura del taller |
| `archivar-expediente` | `ArchivarExpedienteHandler` | Archiva el expediente |
| `actualizar-estado-final` | `ActualizarEstadoFinalHandler` | Fija el estado final del siniestro |
| `enviar-correo` | `EnviarCorreoHandler` | Envía un correo real por SMTP (Gmail) según la plantilla indicada |

Solo `enviar-correo` interactúa con un servicio externo real. El resto simula los sistemas de la aseguradora (base de datos de pólizas, pagos, etc.) y muestra el resultado por consola.

## Datos de prueba para la demo

**Número de póliza** (formato `POL-` + 4 a 8 dígitos; el final determina el resultado):

| Póliza termina en | Comportamiento |
|---|---|
| `999` | Error de sistema → verificación manual de cobertura |
| `000` | Póliza no vigente → rechazo por falta de cobertura |
| `111` | Seguro a terceros (solo colisión y atropello) |
| `222` | Terceros ampliado (colisión, atropello, robo e incendio) |
| cualquier otro | Todo riesgo |

Ejemplos: `POL-1234`, `POL-1999`, `POL-1000`.

**Otros datos:**

- Matrícula con formato `1234ABC`.
- **Camino de fraude:** importe estimado superior a 30.000 € (score `ALTO`).
- **Pérdida total:** en el informe pericial, un coste de reparación superior al 75 % del valor del vehículo.
- Los plazos de los temporizadores están fijados en **1 minuto** (`PT1M`) para poder demostrarlos. Los plazos reales del proceso son 7 días, 8 días y 5 días.

## Servicios y librerías externas

- [Camunda External Task Client](https://docs.camunda.org/manual/7.23/user-guide/ext-client/) 7.23.0
- [Apache Commons Email](https://commons.apache.org/proper/commons-email/) 1.6.0, para el envío de correos por SMTP de Gmail
- [dotenv-java](https://github.com/cdimascio/dotenv-java) 3.0.0, para la configuración mediante `.env`
- [SLF4J Simple](https://www.slf4j.org/) y [Jakarta XML Bind / JAXB](https://eclipse-ee4j.github.io/jaxb-ri/)

## Uso de IA

Este trabajo se ha realizado con ayuda de herramientas de IA. Se han usado estas herramientas para consultar dudas sobre cualquier aspecto del funcionamiento de Camunda. También se ha practicado VibeCoding a la hora de la implementación en Java.
