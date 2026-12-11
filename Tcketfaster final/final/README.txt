SISTEMA DE GESTIÓN Y VENTA DE BOLETOS PARA CONCIERTOS
===================================================

TECNOLOGÍAS
- Java 17
- Maven
- JavaFX 21 (FXML)
- SQLite
- MD5 para almacenar contraseñas con hash (por requisito académico)

CÓMO ABRIR
1. Descomprime SistemaConciertos.zip.
2. Abre Apache NetBeans.
3. Selecciona File > Open Project y elige la carpeta SistemaConciertos.
4. Espera a que Maven descargue las dependencias.
5. Ejecuta el proyecto con Run Project o desde terminal:
      mvn clean javafx:run

BASE DE DATOS
- Se crea automáticamente el archivo conciertos.db en la carpeta de ejecución.
- Tablas: clientes, administradores, conciertos y compras.
- Las compras y cancelaciones actualizan los boletos disponibles dentro de transacciones SQL.

CUENTAS HARDCODEADAS DE DEMOSTRACIÓN
ADMINISTRADOR:
Número de trabajador: ADM001
Contraseña: Admin123*

CLIENTE:
Nombre: Cliente Demo
Nombre de usuario: cliente1
Contraseña: Cliente123*

Los dos registros se insertan automáticamente si no existen. Para cambiar sus datos,
edita las instrucciones INSERT de demostración en BaseDatos.java y elimina el archivo
conciertos.db si deseas que la base se cree nuevamente desde cero.

IMPORTANTE: MD5 no es seguro para almacenar contraseñas en aplicaciones reales porque
es rápido y no utiliza sal. Se implementa únicamente porque fue solicitado para este
proyecto académico. Para producción se recomienda Argon2id, bcrypt o scrypt.
La versión conserva compatibilidad con contraseñas BCrypt de la versión anterior:
cuando una cuenta antigua inicia sesión correctamente, su hash se actualiza a MD5.

FORMATO DE FECHA
AAAA-MM-DD (por ejemplo: 2026-12-15).

FUNCIONES INCLUIDAS
CLIENTE:
- Registro e inicio de sesión.
- Consulta de conciertos activos.
- Compra de varios boletos.
- Consulta de compras activas.
- Cancelación de una compra propia.

ADMINISTRADOR:
- Inicio de sesión con número de trabajador y contraseña.
- Alta de conciertos con precio y límite de boletos.
- Retiro de conciertos de la cartelera (baja lógica para conservar historial).
- Consulta de cartelera.

NOTAS DE ALCANCE
- El prototipo no procesa pagos bancarios reales.
- La cancelación libera todos los boletos de esa compra.
- No se permite editar el límite de un concierto ya creado desde la interfaz.
- La cuenta de administrador inicial es de demostración; para producción se requiere un proceso seguro para crear y administrar cuentas administrativas.
- El archivo SQLite debe conservarse para no perder los datos.

NUEVA FUNCIONALIDAD: CATEGORÍAS
--------------------------------
Se agregaron tres categorías: Deportes, Teatro y Conciertos.

ADMINISTRADOR:
- Selecciona una categoría.
- Agrega eventos a la categoría seleccionada.
- Consulta los eventos de esa categoría.
- Retira eventos de la cartelera de esa categoría.

CLIENTE:
- Puede seleccionar una de las tres categorías.
- Consulta los eventos activos de la categoría seleccionada.
- Puede comprar boletos.
- No puede agregar, quitar ni modificar eventos.
- Conserva la consulta y cancelación de sus propias compras.

BASE DE DATOS:
- La tabla conciertos ahora incluye el campo categoria.
- Al iniciar, el programa revisa si la columna existe y la agrega si falta.
- Los eventos que ya estaban guardados se clasifican automáticamente como "Conciertos".
- No es necesario borrar conciertos.db; la migración conserva clientes, compras y eventos.

NUEVA FUNCIONALIDAD: TIPOS DE BOLETO Y ZONAS
--------------------------------------------
Cada evento puede tener varias modalidades independientes. Algunos ejemplos:
- VIP
- Preferente
- General
- Zona A, Zona B, Platea, Palco u otras que defina el administrador.

ADMINISTRADOR:
- Al crear un evento se genera inicialmente una modalidad General con el precio y
  la cantidad inicial indicados en el formulario.
- Después selecciona el evento y agrega las modalidades que necesite.
- Cada modalidad tiene nombre, precio propio y cantidad inicial de boletos.
- Puede desactivar modalidades sin borrar el historial de compras.
- Los tipos de boleto pueden variar entre eventos y categorías.

CLIENTE:
- Selecciona un evento y después una de sus modalidades disponibles.
- El sistema muestra el precio unitario, la disponibilidad y el total calculado.
- La compra descuenta existencias únicamente de la modalidad elegida.
- La cancelación devuelve los boletos a la modalidad que se compró originalmente.
- El historial conserva el nombre de la modalidad y el precio unitario de la compra.

MIGRACIÓN DE BASE DE DATOS:
- Se agrega la tabla tipos_boleto y nuevos campos a compras.
- Cada evento anterior recibe una modalidad General que conserva su precio y
  disponibilidad actual.
- Las compras anteriores mantienen su información y pueden cancelarse; al cancelar,
  los boletos se liberan en la modalidad General migrada.
- No borres conciertos.db para actualizar el proyecto: la inicialización realiza
  las migraciones automáticamente.

INTERFAZ:
- Se actualizaron las vistas FXML del administrador y del cliente con paneles,
  secciones y controles visuales más claros.
- Los textos de referencia del formulario de eventos cambian según la categoría:
  equipo/disciplina para Deportes, obra/compañía para Teatro y artista/banda para
  Conciertos.

VALIDACIÓN:
- Se verificó la estructura XML de los archivos FXML y del pom.xml.
- Se probó la lógica SQL de migración sobre una copia de la base de datos incluida.
- No fue posible ejecutar una compilación Maven en este entorno porque Maven no está
  instalado. Al abrirlo en NetBeans, permite que Maven descargue las dependencias y
  ejecuta Clean and Build antes de iniciar el proyecto.

NUEVA FUNCIONALIDAD: MÉTODOS DE PAGO Y DISEÑO POR CATEGORÍA
------------------------------------------------------------
CLIENTE:
- Puede elegir Efectivo, Tarjeta de débito, Tarjeta de crédito o Transferencia bancaria.
- Antes de confirmar, se muestra un resumen con evento, zona, cantidad, método elegido
  y total a pagar.
- El método elegido se guarda en el registro de la compra y aparece en Mis compras.
- El prototipo no se conecta con bancos ni pasarelas de pago: registra el método elegido,
  pero no captura datos de tarjetas ni realiza cargos reales.

DISEÑO:
- Se incorporó un banner ilustrado local para cada categoría: Deportes, Teatro y Conciertos.
- El banner y el mensaje cambian automáticamente al seleccionar una categoría.
- Las imágenes se guardan dentro de src/main/resources y no requieren conexión a internet.

BASE DE DATOS:
- Se agrega el campo metodo_pago a compras.
- Si conciertos.db ya existe, la columna se agrega automáticamente y las compras antiguas
  conservan sus datos; las compras previas quedan con el método predeterminado Efectivo.


ACTUALIZACIÓN: TEMA DARK GLASS, CARTELERA CON CARTELES Y TICKETS
----------------------------------------------------------------
INTERFAZ:
- Se aplicó un tema oscuro tipo Dark Glass en inicio, acceso, administración y cliente.
- El estilo utiliza paneles translúcidos, bordes suaves, campos oscuros y botones degradados.

REGISTRO E INICIO DE SESIÓN:
- El registro de cliente exige nombre, usuario y contraseña.
- Se valida nombre de al menos 3 caracteres, usuario de al menos 4 y contraseña de al menos 8.
- Los errores de acceso y validación se presentan en cuadros de diálogo.

CARTELERA E IMÁGENES:
- Al crear un evento, el administrador debe seleccionar una imagen PNG, JPG o JPEG.
- La imagen se copia a la carpeta imagenes_eventos junto al directorio de ejecución y su ruta queda guardada en SQLite.
- El cliente ve los eventos en tarjetas visuales con cartel, categoría, fecha, lugar, disponibilidad y precio inicial.
- Conserva las categorías Deportes, Teatro y Conciertos y las zonas de boletos independientes.
- Para conservar las imágenes al mover el proyecto, conserva también la carpeta imagenes_eventos.

TICKETS:
- Cada compra genera un folio único con formato SC-00000001.
- El folio se guarda en la base de datos y se conserva al cerrar y volver a abrir el sistema.
- El cliente puede consultar sus tickets desde Mis tickets y abrir el comprobante seleccionado.
- El comprobante muestra evento, fecha, lugar, zona, cantidad, precio, total, método registrado y titular.
- Las compras canceladas dejan de aparecer entre los tickets activos y liberan sus existencias.

REGLAS DE NEGOCIO:
- No se permite crear eventos con fechas anteriores al día actual.
- Los eventos pasados no aparecen en la cartelera del cliente y la compra también los bloquea en la capa DAO.
- La fecha debe escribirse en formato AAAA-MM-DD. La validación se realiza en la interfaz y en la capa DAO.
- Se muestran diálogos para errores, confirmaciones y operaciones importantes.

MIGRACIÓN:
- Se agregan automáticamente las columnas imagen en conciertos y ticket_code en compras si faltan.
- Se asignan folios a compras anteriores durante la inicialización.
- No elimines conciertos.db al actualizar: contiene cuentas, eventos, compras y tickets.

ALCANCE DE IMÁGENES Y PAGOS:
- Las imágenes se almacenan localmente, no en un servicio en la nube.
- El método de pago sigue siendo un dato de demostración: no se realiza ningún cargo bancario.
