package com.gselectroCaqueta.accesoyseguridad;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothDevice;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioManager;
import android.media.MediaScannerConnection;
import android.media.MediaScannerConnection.MediaScannerConnectionClient;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.provider.MediaStore;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;  // ← Agrega este import

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AppCompatActivity;

import android.provider.Settings;
import android.text.InputFilter;
import android.util.Log;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.gselectroCaqueta.comunicaciones.BDComunicaciones;
import com.gselectroCaqueta.comunicaciones.CrudComunicaciones;
import com.gselectroCaqueta.comunicaciones.SoapArrays;
import com.gselectroCaqueta.moduloMapas.MapsActivity;
import com.gselectroCaqueta.moduloMapas.NavigationHelper;
import com.gselectroCaqueta.moduloanomalias.AlertaCuentaD;
import com.gselectroCaqueta.moduloanomalias.AnomaliaDeNoLectura;
import com.gselectroCaqueta.moduloanomalias.DialogoCausas;
import com.gselectroCaqueta.moduloanomalias.DialogoInforme;
import com.gselectroCaqueta.modulobluetooth.DeviceListActivity;
import com.gselectroCaqueta.modulobluetooth.btPrintFile;
import com.gselectroCaqueta.modulobluetooth.msgTypes;
import com.gselectroCaqueta.modulobusquedacuenta.ModuloBusquedaCuenta;
import com.gselectroCaqueta.modulobusquedacuenta.ModuloConsultaNoEnviados;
import com.gselectroCaqueta.modulocambiodigitos.ModuloCambioDigitos;
import com.gselectroCaqueta.modulocaptnovedlect.ModuloAdicionarCertificado;
import com.gselectroCaqueta.modulocaptnovedlect.ModuloCaptNovLect;
import com.gselectroCaqueta.modulocaptnovedlect.ModuloConfigFormatoImpresion;
import com.gselectroCaqueta.moduloscannerhardware.ModuloEscanerHardware;
import com.gselectroCaqueta.moduloscannerhardware.ModuloScannerKT40Q;
import com.gselectroCaqueta.sync.ApiMovil;
import com.gselectroCaqueta.sync.ArchivoParaEnvio;
import com.gselectroCaqueta.sync.ColaEnvio;
import com.gselectroCaqueta.sync.ColaEnvioSqlite;
import com.gselectroCaqueta.sync.ColectorLiquidacion;
import com.gselectroCaqueta.sync.ConfigSync;
import com.gselectroCaqueta.sync.EventoMovil;
import com.gselectroCaqueta.sync.ItemLiquidacion;
import com.gselectroCaqueta.sync.LectorCoCobro;
import com.gselectroCaqueta.sync.SincronizacionService;
import com.gselectroCaqueta.tablas.EnvioGPS;
import com.gselectroCaqueta.tablas.Generica;
import com.gselectroCaqueta.tablas.TablaClaseServicio;
import com.gselectroCaqueta.tablas.TablaClienteSalida;
import com.gselectroCaqueta.tablas.TablaCobrosRealizados;
import com.gselectroCaqueta.tablas.TablaContadorSalida;
import com.gselectroCaqueta.tablas.TablaConvenios;
import com.gselectroCaqueta.tablas.TablaDescripcionConceptos;
import com.gselectroCaqueta.tablas.TablaEncabezado;
import com.gselectroCaqueta.tablas.TablaEntradaClientes;
import com.gselectroCaqueta.tablas.TablaFestivos;
import com.gselectroCaqueta.tablas.TablaMedidorEntrada;
import com.gselectroCaqueta.tablas.TablaMensajes;
import com.gselectroCaqueta.tablas.TablaMunicipios;
import com.gselectroCaqueta.tablas.TablaRangos;
import com.gselectroCaqueta.tablas.TablaRegistroDeEntrada;
import com.gselectroCaqueta.tablas.TablaRegistroSalida;
import com.gselectroCaqueta.tablas.TablaTarifas;
import com.gselectroCaqueta.tablas.UtilPlanos;
import com.gselectroCaqueta.impresion.AdaptadorMovil;
import com.gselectroCaqueta.impresion.AjustesImpresora;
import com.gselectroCaqueta.impresion.ColaImpresion;
import com.gselectroCaqueta.impresion.DatosFactura;
import com.gselectroCaqueta.impresion.NotaRetencion;
import com.gselectroCaqueta.impresion.RenderFactura;
import com.gsutil.AsyncResponse;
import com.gsutil.DatosWS;
import com.gsutil.Printzpl;
import com.gsutil.Utils;
import com.gsutil.UtilsNet;
import com.gsutil.WSSoap;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;

import io.realm.Realm;

public class MenuDeLiquidacion extends AppCompatActivity implements AsyncResponse, View.OnClickListener {
    private static final String TAG = "Menu Liquidacion - btprint";
    ImageButton imagenPrinter;
    private static int TAKE_PICTURE = 1;
    private AudioManager audiom;
    TablaEncabezado tablaEncabezado = new TablaEncabezado();
    public final int ADICINCERTIFCAD_REQUEST_CODE = 6680;//Ax para Recibir de la actividad del Modulo de Adicionar Verificacion
    public final int ADICINRVERFCION_REQUEST_CODE = 6679;//Ax para Recibir de la actividad del Modulo de Adicionar Verificacion
    public final int ADICIONARNOVDAD_REQUEST_CODE = 6674;//Ax para Recibir de la actividad del Modulo de Novedad Lectura
    public final int ANOMALIA_REQUEST_CODE = 6676;//Ax para enviar a actividad Anomalias, ESTE NUMERO ES ARBITRARIO
    public final int BUSQUEDA_REQUEST_CODE = 6678;//Ax para Recibir de la actividad de busqueda cerrada, ESTE NUMERO ES ARBITRARIO
    public final int CAPT_COMENTARIO_REQUEST_CODE = 6675;//Ax para Recibir de la actividad del menu capturar comentario cerrada
    public final int CHATINSETAR_REQUEST_CODE = 6682;
    public final int CONFIGFORMATIMP_REQUEST_CODE = 6681;//Ax para Recibir de la actividad del Modulo de Configuracion Formato Impresion
    public final int CONSULTNONVIADS_REQUEST_CODE = 6677;//Ax para Recibir de la actividad del Modulo de Consulta No Enviados
    public final int SELECCIONDELOTE_REQUEST_CODE = 6672;//Ax para Recibir de la actividad del Modulo de Sel lote
    public final int SCANNER_TECHDATA_REQUEST_CODE = 6683;//Ax para Recibir de la actividad del Modulo de Sel lote
    public final int ALERTACUENTADIRECTA_REQUEST_CODE = 6685;
    public final int CAMBIODIGITOS_REQUEST_CODE = 6686;
    public final int CAMARA_LECTURA_REQUEST_CODE = 6687; // OCR lectura de medidor
//se crean nuevas variablles para valorizar los consumos por los meces que aplicara el convenio esto por los trimestrales

 double PesosEnergiaConvenio=0;
 double PesosEnergiaContrConvenio=0;
 double PesosEnergiaReactConvenio=0;
 double PesosEnergiaReactContrConvenio=0;
    // ── OCR ──────────────────────────────────────────────────────────────────
    // true  → la siguiente foto es del medidor: se lanzará CamaraLecturaActivity
    // false → foto normal (causal, informe, supervisor) sin OCR
    boolean esFotoMedidor = false;
    /**
     * EBSA: el OCR queda apagado; la camara toma foto normal. Desde el menu ("Habilitar OCR en esta cuenta") se enciende
     * solo para la cuenta en pantalla: al pasar a otra cuenta se apaga solo.
     */
    private String cuentaConOcr = "";

    /**
     * Hay un dialogo propio esperando respuesta (informe de desviacion o consumo impreso). Mientras tanto quien llamo a
     * procesarLectura ya cerro los archivos de facturacion: al responder hay que reabrirlos antes de seguir, y cerrarlos
     * al terminar solo si no quedo otro dialogo pendiente. Sin esto las escrituras quedaban bloqueadas ("archivo
     * cerrado" en LOGEVENTOS): la factura salia y se enviaba, pero CLIENTE.SDA quedaba en L y CO_COBRO sin liquidar.
     */
    private boolean dialogoEnCurso = false;

    private void cerrarArchivosSiNoHayPendiente() {
        if (!dialogoEnCurso && !ventanaConsumo) cerrarArchivosFacturacion();
    }

    /** Verificacion del consumo impreso en consumo alto: lo que salio en "Total Consumo" de la ultima factura. */
    private static final int INTENTOS_CONSUMO_IMPRESO = 3;
    private long consumoImpreso = -1;
    private String cuentaConsumoImpreso = "";
    /** Cuenta ya verificada (o que agoto los intentos) para no volver a pedirlo en la misma toma. */
    private String cuentaConsumoVerificada = "";
    /** Cuenta que agoto los intentos sin coincidir: el envio lleva el sufijo VCONS en descanomalia. */
    private String cuentaConsumoNoVerificado = "";
    boolean yaTomoFotoOcr = false;   // ← AGREGAR
    String  lecturaOcrCapturada  = ""; // lectura que devolvió el OCR para comparar
    boolean fotoOcrObligatoria   = false; // MODIFICACIONES==1: foto OCR obligatoria
    // ── Validación de proximidad al predio ───────────────────────────────────
    private static final int UBI_NO_VALIDADO     = 0;
    private static final int UBI_DENTRO_RANGO    = 1;
    private static final int UBI_FUERA_RANGO     = 2;
    private static final int UBI_SIN_COORDENADAS = 3;
    private static final int UBI_SIN_GPS         = 4;
    private int estadoUbicacion = UBI_NO_VALIDADO;
    private float  distanciaActualPredioMetros = -1f;
    private int intentosLecturaFueraRango = 0;  // contador de intentos fuera de rango
    /** Radio por defecto si GENERAL.TXT no trae la distancia de la ruta. */
    private static final float RADIO_POR_DEFECTO_METROS = 100f;

    /**
     * Distancia maxima al predio para tomar la lectura: la de la ruta (enrutador, "Distancia"), que el servidor
     * escribe en GENERAL.TXT (posiciones 105-107) y GuiAcceso deja en VariablesGlobales.distanciagps. Antes era 100 fijo.
     * Valores menores a 2 m no son distancias (los ciclos viejos traian 1 como bandera): se usa el defecto.
     */
    private float radioPermitidoMetros() {
        try {
            float r = Float.parseFloat(VariablesGlobales.getDistanciagps().trim());
            return r >= 2f ? r : RADIO_POR_DEFECTO_METROS;
        } catch (RuntimeException e) {
            return RADIO_POR_DEFECTO_METROS;
        }
    }
    private static final int MAX_INTENTOS_FUERA_RANGO = 3;
    // ─────────────────────────────────────────────────────────────────────────

    public final int PERMISSION_EXTERNAL_STORAGE = 2442;
    public int[] posicfotocont;
    public int[] posicLblCont;

    public EnvioGPS misenvios = new EnvioGPS();
    public EnvioGPS MisEnviosHilos = new EnvioGPS();
    public File logfile; //Ax: Es para los log de error
    public String nombreDeArchivo = "";
    public String[] Archivos_CPCAN; //ver ...envios aforos, novedades etc
    public TablaCobrosRealizados InfoCobrosHilos = new TablaCobrosRealizados();
    AnomaliaDeNoLectura anomaliaDeLectura = new AnomaliaDeNoLectura();
    ApuntadorCliente miApuntador = new ApuntadorCliente();
    AsyncCallChat taskChat = null;
    DatosWS wsoap = new DatosWS("", "", "", 0);
    NotificationCompat.Builder notificacion;
    int ArchivosCorruptos = 0;
    boolean reimpresion_factura = false; //indica si retorna del MostrarAlertDialog cuando es llamado de reimpresiondefactura
    boolean modoRetorna = false; //indica si retorna del MostrarAlertDialog con un si o un no.
    boolean verificaBarras = false; //Variable para verificar barra impresa en Rural.
    Boolean activaLectorBarras = true;
    boolean banderaChat = false;
    boolean banderaWsOcupado = false; //Ax: es para inhabilitar acciones mientras se eejcta asyntask
    Boolean conn = true; //Ax: guarda estado si la impresora para permitir uso de botones
    boolean controlEdit = false;
    Boolean imprimirFactura = true;
    boolean noactforesult = true; //Ax: me indica si vengo del activityresult (MODULORESPUESTA_REQUEST_CODE)
    boolean procesandoenvioenHilos_chat = false;
    Boolean prt = true; //Ax: solo se usa para dar efecto de conectando... a impresora
    boolean salirse = false;
    boolean ventanaConsumo = false;
    boolean fotoynovedad = false;
    Boolean variableTomarDatosLectura = false;
    double pesosenergiatrimestra = 0;
    double subsidiocontribucionreactiva = 0;
    double valorconsumo = 0;
    double valorLiquidacionEmpleado = 0;
    double valorrango1;
    double valorreferenciareactiva = 0;
    double Valor1ParaConvenio = 0;
    double Valor2ParaConvenio = 0;
    double Pesos_energia_trimestra = 0;
    double TotalAseo = 0;

    boolean medidorCero = false;
    String comandoconceptosAseo="";
    File logPrint; //Ax: Es para guardar la de mac de impresora bluetooth
    ImageButton btnActivaScanner;
    View btnAnomalia, btnBuscar, btnTomarFoto; // lectura v2: botones con texto
    View btnAdelante;
    View btnAtras;
    ImageButton btnFotografia;
    View btnPrimero;
    View btnUltimo;

    ImageView imagenChat;
    ImageView imagenLiquid_1;
    ImageView imagenLiquid_2;
    ImageView imagenLiquid_3;
    ImageView imagenRed;

    public boolean tryAlL = false;
    int conttryall = 0;
    public static int contocup = 0;
    int alterno;
    String cod_cuentaUlt_foto = "999999999";
    String mesUlt_foto = "99";
    String nrocontadordb = "";
    int apuntadortarifaactiva = 1;
    int apuntadortarifaCT = 0;
    /** Cuenta de la liquidacion automatica a la que corresponde la tarifa de reactiva puesta. */
    private String cuentaTarifasAutomatica = "";
    int apuntadortarifareactiva = 0;
    int banderaadicionarNovedad = 0; //Ax: para saber que ya se contesto un alert dialog
    int banderaCuentaContratada = 0; //Ax: para saber que ya se contesto un alert dialog
    int capRegistroActual = 0;//Captura registro actual que se esta procesando, para los que regresan de otras actividades
    private static final String ESTADO_CAP_REGISTRO = "capRegistroActual";

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(ESTADO_CAP_REGISTRO, capRegistroActual); // se restaura en onCreate (retorno de la camara OCR)
    }
    int cc_indlectura;//Ax: Para recuperar datos de procesarlectura
    int cc_primero;//Ax: Para recuperar datos de procesarlectura
    int conexionGPRSActiva = 1;
    int contadorChat = 0;
    int contadorCuentasGPS = 0; //Ax: cuenta 5 min para enviar este archivo(CuentasGPS) solo para supervisores
    int contadorCuentasGPS_346 = 1800; //Ax: cuenta 30,40 y60 min por si un supervisor no ha hecho nada
    int contadorCuentasGPS_ctrl = 0; //Ax: cuenta 30,40 y60 min por si un supervisor no ha hecho nada
    int encenderEstadoActualGPS = 1;
    int ErroresDeEnvio = 0;
    int exitoImagen = 0;//Ax: = 1 si la imagen se tomó
    int fuePromediado = 0;// ESTA VARIABLE NOS INDICARA SI SE PROMEDIO AL MOMENTO DE IMPRIMIR LA FACTURA POR SU CRITOCA ALTA
    int indicadorManual = 0;
    int llamoatomarfoto = 0;
    int finalizolectura = 0;
    int leyoCoordenadas = 0;
    int moverGrafico = 0;
    int msgCorto = 1000;//200

    // The Handler that gets information back from the VariablesGlobales.btPrintService
    private final Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case msgTypes.MESSAGE_STATE_CHANGE:
                    setConnectState(msg.arg1);

                    switch (msg.arg1) {
                        case btPrintFile.STATE_CONNECTED:
                            addLog("connected to: " + VariablesGlobales.mConnectedDeviceName);
                            VariablesGlobales.mConversationArrayAdapter.clear();
                            break;
                        case btPrintFile.STATE_CONNECTING:
                            addLog("connecting...");
                            break;
                        case btPrintFile.STATE_LISTEN:
                            addLog("connection ready");
                            break;
                        case btPrintFile.STATE_IDLE:
                            addLog("STATE_NONE");
                            break;
                        case btPrintFile.STATE_DISCONNECTED:
                            addLog("disconnected");
                            break;
                    }
                    break;
                case msgTypes.MESSAGE_WRITE:
                    byte[] writeBuf = (byte[]) msg.obj;
                    // construct a string from the buffer
                    String writeMessage = new String(writeBuf);
                    VariablesGlobales.mConversationArrayAdapter.add("Me:  " + writeMessage);
                    break;
                case msgTypes.MESSAGE_READ:
                    byte[] readBuf = (byte[]) msg.obj;
                    // construct a string from the valid bytes in the buffer
                    String readMessage = new String(readBuf, 0, msg.arg1);
                    VariablesGlobales.mConversationArrayAdapter.add(VariablesGlobales.mConnectedDeviceName + ":  " + readMessage);
                    addLog("recv>>>" + readMessage);
                    break;
                case msgTypes.MESSAGE_DEVICE_NAME:
                    // save the connected device's name
                    VariablesGlobales.mConnectedDeviceName = msg.getData().getString(msgTypes.DEVICE_NAME);
                    mensajeT("Connected to " + VariablesGlobales.mConnectedDeviceName, msgCorto);
                    updateConnectButton(false);

                    break;
                case msgTypes.MESSAGE_TOAST:
                    mensajeT(msg.getData().getString(msgTypes.TOAST), msgCorto);
                    addLog(msg.getData().getString(msgTypes.TOAST));
                    break;
                case msgTypes.MESSAGE_INFO:
                    addLog(msg.getData().getString(msgTypes.INFO));
                    String s = msg.getData().getString(msgTypes.INFO);
                    if (s.length() == 0)
                        s = String.format("int: %i" + msg.getData().getInt(msgTypes.INFO));
                    break;
            }
        }
    };
    int msgLargo = 1700;//1000
    int msgMedio = 1400;//500
    int noavanzalinea = 0;
    int predio_temporal = 1;
    int procesandoenvioenHilos = 0;
    int procesandoenvioenHilos_CPCAN = 0;
    int reimprimirxerror = 0;
    int sinBarSence = 0;
    int EsImpresora521 = 1;
    int tiempoInactivolaImpresora = 0;
    int tipoFotoDigital = 0;
    int trama = 100;
    int vecesImagen = 0;//Ax: Captura la cantidad de reintentos de tomar una foto
    Resources rs;
    ScrollView scroll; //Ax: para cambiar el tamaño del scrollview

    private String namePhoto;
    String RutaZip = ""; //Ax: Nombre del zip a enviar al servidor
    String nombredelaImagen_2 = "";
    String usarScannerHardware = ""; //indica si se debe usar el scanner LASER del techdata PA700 o se usa la camara del cel.
    String PCODIGO = "";
    String NROCONTADOR = "";
    String IDCONTADOR = "";
    String LECTURAFACTURADA = "";
    String CONSUMOLIQUIDADO = "";
    String CAUSANOLECTURA = "";
    // Fecha de la lectura facturada que llega en el archivo de liquidación automática. Si viene vacía, la
    // liquidación usa la fecha del equipo (hoy). Se fija por cada línea del archivo y se limpia al terminar.
    String FECHAFACTURADA = "";
    String CuentaDiferencias = "";
    String altitudReportadaGPS = "0";
    String cadenaconceptosimpresos = "";
    String causadenolectura1 = "";
    String causadenolectura2 = "";
    String causadenolectura3 = "";
    String causadenolectura4 = "";
    String causadenolectura5 = "";
    String causal = "";//Captura causales de lectura que regresan de otras actividades
    String cc_causaact;//Ax: Para recuperar datos de procesarlectura
    String cc_lecturaact;//Ax: Para recuperar datos de procesarlectura
    String Ciclo = "0000";//Ax: cargados desde archivo nombre
    String criticaPDA1 = "";
    String criticaPDA2 = "";
    String criticaPDA3 = "";
    String criticaPDA4 = "";
    String criticaPDA5 = "";
    String digitos1 = "";
    String digitos2 = "";
    String digitos3 = "";
    String digitos4 = "";
    String digitos5 = "";
    String Division = "0";
    String esComprimido = "";
    String fechaanteriorenformato = "";
    String fechayHoraReportadaGPS = getPhoneDate() + " " + getPhoneHour();
    String idContador1 = "";
    String idContador2 = "";
    String idContador3 = "";
    String idContador4 = "";
    String idContador5 = "";
    String impresora = "";
    String intentos1 = "";
    String intentos2 = "";
    String intentos3 = "";
    String intentos4 = "";
    String intentos5 = "";
    String latitudActualGpg = "0.00";
    String lector = "";
    String lecturaAnterior1 = "";
    String lecturaAnterior2 = "";
    String lecturaAnterior3 = "";
    String lecturaAnterior4 = "";
    String lecturaAnterior5 = "";
    String lecturaModificada11 = "";
    String lecturaModificada12 = "";
    String lecturaModificada13 = "";
    String lecturaModificada14 = "";
    String lecturaModificada15 = "";
    String lecturaModificada21 = "";
    String lecturaModificada22 = "";
    String lecturaModificada23 = "";
    String lecturaModificada24 = "";
    String lecturaModificada25 = "";
    String lecturaTomada1 = "";
    String lecturaTomada2 = "";
    String lecturaTomada3 = "";
    String lecturaTomada4 = "";
    String lecturaTomada5 = "";
    String longitudActualGpg = "0.00";
    String mensajeNovedad = "";
    String mesenformato = "";
    String metodo = ""; //Ax: lleva el metodo a ejecutar en Asyntask
    String verificaBarrasCuenta = "";
    String Municipio = "000";
    String MODO = "";
    String nivelOperador = "";
    String nombredelaImagen = "";//Ax: Captura el nombre del archivo de imagen
    String nombrefoto = ""; //Ax: lleva el nombre de la foto que se creara para despues mandarla a optimizar
    String nroContador1 = "";
    String TipoEnergia1 = "";
    String nroContador2 = "";
    String nroContador3 = "";
    String nroContador4 = "";
    String nroContador5 = "";
    String numeroDeSatelitesGPS = "0";
    String paginaWs = "";
    String RutaAdministrador = "";
    String EsComprimido = "";
    String cadenaURLapi = "";
    int puertoAPI = 0;
    String periodoactual = "";
    String respuesta = "";
    String rutaAdministrador = "";
    String rutaCargadaPDA = "";
    String Seccion = "000";
    String serialPDA = "000000000000000";
    String terminal = "";
    String ultimaCriticaLectura = "  ";
    String ultimaLongitud = "0.12";
    String URL = "";
    String valor_alumbradopublico = "0";
    String valor_energia = "0";
    String valorLeidoFactura = "0";
    String velocidadGPS = "0";
    String TipoMedida1 = "";
    String TipoMedida2 = "";
    String TipoMedida3 = "";
    String TipoMedida4 = "";
    String TipoMedida5 = "";
    String[] arma_cuentasGps = new String[6];//Ax. guarda datos para la funcion guardarcoordenadas
    String lecturaT = "";
    String nombreBackup = "";

    TablaClaseServicio tablaClaseServicio = new TablaClaseServicio();
    TablaClienteSalida infoClienteSalida = new TablaClienteSalida();
    TablaCobrosRealizados infoCobrosLiquidados = new TablaCobrosRealizados();
    // Envío por API v1: líneas de ENVIOGPRS de la cuenta en curso, se encolan al terminar guardarEnvioGPRS*.
    private final ColectorLiquidacion colectorLiquidacion = new ColectorLiquidacion();
    TablaContadorSalida medidorSalida = new TablaContadorSalida();
    TablaConvenios tablaConvenio = new TablaConvenios();
    TablaDescripcionConceptos descripcionConcepto = new TablaDescripcionConceptos();
    TablaEntradaClientes infoClienteEntrada = new TablaEntradaClientes();
    TablaFestivos misFestivos = new TablaFestivos();
    TablaMedidorEntrada infoMedidorEntrada = new TablaMedidorEntrada();
    TablaMunicipios municipio = new TablaMunicipios();
    TablaRegistroDeEntrada infoRegistroEntrada = new TablaRegistroDeEntrada();
    TablaRegistroSalida infoRegistroSalida = new TablaRegistroSalida();
    TablaTarifas tablaTarifa = new TablaTarifas();
    TableLayout tablaResumen;
    // Tarjeta del cliente (cuenta, nombre, direccion) y filas reutilizables del detalle.
    TextView txtCabCuenta;
    TextView txtCabNombre;
    TextView txtCabDireccion;
    TextView txtCabMarca;
    TextView txtTipoMedida;
    TextView txtSentidoRuta;
    // Indicador de envio (como en Lecturas): visible mientras haya tareas AsyncCallWS en curso.
    View progressEnvio;
    private int enviosEnCurso = 0;

    /** Llamar en el hilo UI al iniciar una tarea de envio. */
    private void iniciarIndicadorEnvio() {
        enviosEnCurso++;
        if (progressEnvio != null) progressEnvio.setVisibility(View.VISIBLE);
    }

    /** Llamar en el hilo UI al terminar (o cancelarse) una tarea de envio. */
    private void finalizarIndicadorEnvio() {
        if (enviosEnCurso > 0) enviosEnCurso--;
        if (enviosEnCurso == 0 && progressEnvio != null) progressEnvio.setVisibility(View.INVISIBLE);
    }
    private final java.util.ArrayList<View> filasDetalle = new java.util.ArrayList<>();
    private int filasDetalleUsadas = 0;
    TextView lblInfoMedida;
    TextView lblpuntero;
    TextView txtLatitud;
    EditText txtElectura;//TextView txtLecturaActual;
    TextView txtLongitud;
    TextView txtDistancia;
    TextView txtMedidorCuenta;
    Thread myThread; //Ax: publico para poder detenerlo
    Utils utils = new Utils();//Ax log y utilidades
    VariablesGlobales variables = new VariablesGlobales();

    int requierenovedad = 0;
    private NotificationManager nm;
    private String name = "";

    String reporteEstadoCritica = "";
    TablaRangos misRangos = new TablaRangos();
    private static final int NOTIF_ALERTA_ID = 0;

    String PromedioCliente1 = "0";
    String PromedioCliente2 = "0";
    String PromedioCliente3 = "0";
    String PromedioCliente4 = "0";
    int TieneCausal40 = 0;

    String ULTIMOMEDIDORLEIDO = "";
    String ultimaMARCALEIDO = "";
    String fecha_corte = "";
    String fecha_vencimiento = "";
    String costoservicio = "";

    String MensajeFoes = "";
    String aseo = " ";
    String alumbrado = "               ";
    String periodofacturado = "";
    String subsidiocontribucion = "";
    String LiquidacionConsumo1 = "     1234";
    String LiquidacionConsumo2 = "     56789";
    String LiquidacionConsumo3 = "    123123";
    String LiquidacionConsumo4 = "22222     ";
    String SubsidioAseo = "0";
    int TieneConcepto51 = 0;
    String comandoconceptos = "";
    String comandocartera = "ZZZZZZZZ";
    String comandofinanciacion = "";
    double sumarbloqueenergia = 0;

    String MunAcuerdo = "";
    String NroAcuerdo = "";
    String DirAcuerdo = "";
    String TelAcuerdo = "";

    public String anosperiodos = "";
    public String mesesperiodos = "";
    public String consumosperiodos = "";
    //iniciar creacion de barras
    String causadesc2;

    int dias = 0;
    int dias2 = 0;
    int LeyoActiva = 0;

    int contadorEnvioCuentasGPS = 0;

    String terminalImei = "";
    String fechaSatelite = getPhoneDate();
    String variableResumenLiquidacion = "";
    String causaTem = "";
    boolean validarCausaAR = false;
    boolean activaCritica = false;
    int indicadorReactivo40 = 0;

    //nueva variable para tarea mapa kim
    public final int MAPA = 6700;
    String valfamilia = "1";
    int filaseleccionada = 0;
    Keyboard mKeyboard;
    KeyboardView mKeyboardView;
    public File logEnvio = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/LOGENVIO.LOG");
    BDifNull bDifNull;

    //------ Teclado Nuevo ---------
    CardView Boton0;
    CardView Boton1;
    CardView Boton2;
    CardView Boton3;
    CardView Boton4;
    CardView Boton5;
    CardView Boton6;
    CardView Boton7;
    CardView Boton8;
    CardView Boton9;
    ImageView Delete;
    TextView Enter;

    SparseArray<String> sparseArray = new SparseArray<>();
    StringBuilder code = new StringBuilder();
    //------- Fin Teclado Nuevo ----

    int NroEnvios = 0;
    int vecesRea = 0;

    String coordenadaLongitud = "";
    String coordenadaLatitud = "";
    String CodCuenta = "";
    String IndRegis = "";
    String FechayHoraLectura = "";
    String FechaGps = "";
    String HoraGps = "";
    Dialog dialogloading = null;
    String CuentasProblema = "";
    int Noleidas = 0;
    int LeidasNoenviadas = 0;

    int ValidandoNoEnv = 0;
    Context ctx;
    String msg_val = "";
    int entrega_carta = 0;
    /** El tecnico contesto "No imprimir" (o cerro) la pregunta "¿Imprime la factura?" de esta cuenta: sin factura
     *  no se entrega la carta de la analitica. La retencion automatica (critica 18/40) no pasa por aqui. */
    boolean facturaNoImpresaPorTecnico = false;
    String msgAdmon = "";
    private Uri imageUri;
    int CodigoIntent = 0;
    String nameForIntent = "";

    @RequiresApi(api = Build.VERSION_CODES.O)
    @SuppressLint("HardwareIds")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            // Si Android mato el proceso mientras estaba la camara OCR, se recupera el registro en curso.
            capRegistroActual = savedInstanceState.getInt(ESTADO_CAP_REGISTRO, 0);
        }
        setContentView(R.layout.activity_menu_de_liquidacion);
        bDifNull = new BDifNull(this);
        ctx = this;

        nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        notificacion = new NotificationCompat.Builder(this);

        scroll = (ScrollView) findViewById(R.id.scroll); //Ax: vista para cambiar el tamaño del scroll
        final View activityRootView = findViewById(R.id.panelLecturas1);

        rs = this.getResources();
        // tablaResumen se usa como contenedor vertical de filas item_dato_cliente (ver llenarListaCliente).
        // Antes: TableRow por codigo con setStretchAllColumns(true), que anulaba los pesos 1:3 y deformaba las filas.
        tablaResumen = (TableLayout) findViewById(R.id.tablaResumen);
        txtCabCuenta = (TextView) findViewById(R.id.txtCabCuenta);
        txtCabNombre = (TextView) findViewById(R.id.txtCabNombre);
        txtCabDireccion = (TextView) findViewById(R.id.txtCabDireccion);
        txtCabMarca = (TextView) findViewById(R.id.txtCabMarca);
        txtTipoMedida = (TextView) findViewById(R.id.txtTipoMedida);
        txtSentidoRuta = (TextView) findViewById(R.id.txtSentidoRuta);
        txtTituloLectura = (TextView) findViewById(R.id.txtTituloLectura);
        progressEnvio = findViewById(R.id.progressEnvio);
        configurarMenuLateral();

        btnAnomalia = findViewById(R.id.btnAnomalia);
        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnBuscar = findViewById(R.id.btnBuscar);
        prepararLinterna();
        txtCritica = findViewById(R.id.txtCritica);
        txtAvisoDesviacion = findViewById(R.id.txtAvisoDesviacion);
        if (txtAvisoDesviacion != null) txtAvisoDesviacion.setOnClickListener(v -> ocultarAvisoDesviacion());
        prepararChipContenedor();

        txtMedidorCuenta = (TextView) findViewById(R.id.txtMedidorCuenta);
        lblInfoMedida = (TextView) findViewById(R.id.lblInfoMedida);
        txtElectura = (EditText) findViewById(R.id.txtElectura);
        lblpuntero = (TextView) findViewById(R.id.lblpuntero);
        txtLatitud = (TextView) findViewById(R.id.txtLatitud);
        txtLongitud = (TextView) findViewById(R.id.txtLongitud);
        txtDistancia = (TextView) findViewById(R.id.txtDistancia);
        lblInfoMedida.setFocusable(false);
        lblpuntero.setFocusable(false);
        txtMedidorCuenta.setFocusable(false);

        imagenChat = (ImageView) findViewById(R.id.imagenChat);
        txtMensajesNoLeidos = (TextView) findViewById(R.id.txtMensajesNoLeidos);
        imagenLiquid_1 = (ImageView) findViewById(R.id.imagenLiquid_1);
        imagenLiquid_2 = (ImageView) findViewById(R.id.imagenLiquid_2);
        imagenLiquid_3 = (ImageView) findViewById(R.id.imagenLiquid_3);

        imagenPrinter = (ImageButton) findViewById(R.id.imagenPrinter);
        imagenRed = (ImageView) findViewById(R.id.imagenRed);

        btnAdelante = findViewById(R.id.btnAdelante);
        btnAtras = findViewById(R.id.btnAtras);
        btnPrimero = findViewById(R.id.btnPrimero);
        btnUltimo = findViewById(R.id.btnUltimo);

        pintarRed(R.drawable.redinativa); //Ax: colocar el icono de red inactiva

        //------ Teclado Nuevo ------
        Boton0 = (CardView) findViewById(R.id.Boton0);
        Boton1 = (CardView) findViewById(R.id.Boton1);
        Boton2 = (CardView) findViewById(R.id.Boton2);
        Boton3 = (CardView) findViewById(R.id.Boton3);
        Boton4 = (CardView) findViewById(R.id.Boton4);
        Boton5 = (CardView) findViewById(R.id.Boton5);
        Boton6 = (CardView) findViewById(R.id.Boton6);
        Boton7 = (CardView) findViewById(R.id.Boton7);
        Boton8 = (CardView) findViewById(R.id.Boton8);
        Boton9 = (CardView) findViewById(R.id.Boton9);
        Delete = (ImageView) findViewById(R.id.delete);
        Enter = (TextView) findViewById(R.id.Btn_ok);

        Boton0.setOnClickListener(this);
        Boton1.setOnClickListener(this);
        Boton2.setOnClickListener(this);
        Boton3.setOnClickListener(this);
        Boton4.setOnClickListener(this);
        Boton5.setOnClickListener(this);
        Boton6.setOnClickListener(this);
        Boton7.setOnClickListener(this);
        Boton8.setOnClickListener(this);
        Boton9.setOnClickListener(this);
        Delete.setOnClickListener(this);

        sparseArray.put(R.id.Boton0, "0");
        sparseArray.put(R.id.Boton1, "1");
        sparseArray.put(R.id.Boton2, "2");
        sparseArray.put(R.id.Boton3, "3");
        sparseArray.put(R.id.Boton4, "4");
        sparseArray.put(R.id.Boton5, "5");
        sparseArray.put(R.id.Boton6, "6");
        sparseArray.put(R.id.Boton7, "7");
        sparseArray.put(R.id.Boton8, "8");
        sparseArray.put(R.id.Boton9, "9");

        //------ Fin Teclado Nuevo ---------------------------------

        String androidId = "";

        wsoap.delegate = this;//Axx Ax: tarea asincrona para enviar datos aqui a processFinish

        Runnable myRunnableThread = new Reloj3();
        myThread = new Thread(myRunnableThread);
        myThread.start();
        Bundle bundle = getIntent().getExtras();
        Log.e("TAG VALISNULL", "fila " + bundle.getString("fila"));
        Log.e("TAG VALISNULL", "operario " + bundle.getString("operario"));
        Log.e("TAG VALISNULL", "terminal " + bundle.getString("terminal"));
        Log.e("TAG VALISNULL", "impresora " + bundle.getString("impresora"));
        Log.e("TAG VALISNULL", "path " + bundle.getString("path"));
        Log.e("TAG VALISNULL", "nivelOperador " + bundle.getString("nivelOperador"));

        if (bundle.getString("fila") != null && bundle.getString("operario") != null && bundle.getString("terminal") != null && bundle.getString("impresora") != null &&
                bundle.getString("path") != null && bundle.getString("nivelOperador") != null) {
            filaseleccionada = Integer.parseInt(bundle.getString("fila")); //Ax: La fila que tal vez fue seleccionada en resumen, si no, es -1

            if (filaseleccionada > 0) {
                VariablesGlobales.registroactual = filaseleccionada;
            }

            variables.setGlobaloperario(bundle.getString("operario"));
            lector = bundle.getString("operario");
            terminalImei = bundle.getString("terminal");
            impresora = bundle.getString("impresora");
            VariablesGlobales.directorioactual = CarpetaApp.base(bundle.getString("path"));

            nivelOperador = bundle.getString("nivelOperador");//kim
            serialPDA = terminalImei;// getSerialNumber();
            terminal = terminalImei;
        }
        if (serialPDA == null || lector == null) {
            Log.e("Tag null ", "Entra a es nulo");
            esNulo();
        }

        String externalpath = ctx.getExternalFilesDir(null).getParent();
        String hardcoding = "/Android/data/";//Ax: todo: cambiar este hardcoding

        if (externalpath.contains(hardcoding)) {
            externalpath = externalpath.substring(0, externalpath.indexOf(hardcoding));
        }

        VariablesGlobales.directorioactual = CarpetaApp.base(externalpath);

        dias = variables.diasvence;
        dias2 = variables.diascorte;

        logfile = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/LOGEVENTOS.LOG");
        logPrint = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/PRINTER.LOG");
        if (!cargarArchivoNombre()) {
            mensajeT("Problema con la carga de Archivo: Nombre", msgLargo);
            return;
        }

        if (CargarArchivoCarga()) {
            mensajeT("No hay Archivo de Soporte...\n //ArchivosCarga.cfi", msgLargo);
        }

        if (!getParamsWs()) {
            String g = "NO hay IP configurada! Realice ajustes";
            mensajeT(g, msgLargo);
        }

        File ffile = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/" + "F" + Ciclo + Municipio + Seccion + Division);
        if (!ffile.exists()) {
            try {
                ffile.createNewFile();
            } catch (IOException e) {
                mensajeT("No se pudo crear el archivo F", msgLargo);
                utils.Log(logfile, "[menuDeLiquidacionLoad()]: Error: " + e);
            }
        }
//        if (!crearvaloresImp())

        menuDeLiquidacionLoad();

//        btnActivaScanner.setOnClickListener(new OnClickListener() {
//
//            @Override
//            public void onClick(View v) {1117786031
//
//
//        btnFotografia.setOnClickListener(new OnClickListener() {
//
//            @Override
//
        Delete.setOnLongClickListener(v -> {
            // Lectura v2: Borrar sostenido limpia toda la lectura.
            txtElectura.setText("");
            code.setLength(0);
            return true;
        });
        Delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int posCursor = txtElectura.length();
                if (posCursor > 0) {
                    txtElectura.setText(txtElectura.getText().delete(posCursor - 1, posCursor));
                    code.setLength(txtElectura.length());
                }
            }
        });

        Enter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                txtLecturaActualKeyPress(5);

                code.setLength(0);
            }
        });
        btnBuscar.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                opcionMenu(6);
            }
        });

        btnAnomalia.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                code.setLength(0);
                opcionMenu(1);
            }
        });

        btnTomarFoto.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                code.setLength(0);
                opcionMenu(11);
            }
        });

//
//        txtLecturaActual.addTextChangedListener(new TextWatcher() {
//
//                //se comenta para usar el unitech  el laser lector de codigo de barras
//
//
//
//
//
//
//                    if (s.length() > VariablesGlobales.intcontroltexto)//intcontroltexto se llena en otro lado y depende de lo que se va a liquidar
//
//
//        txtLecturaActual.setOnEditorActionListener(new OnEditorActionListener() {
//
//            @Override
//
//

//        txtInformeEscrito.setOnKeyListener(new OnKeyListener() {
//
//            @Override
//
//                if (event.getAction() == KeyEvent.ACTION_DOWN)

        imagenChat.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View arg0) {
                if (infoClienteEntrada.gettablaEntradaClientes_Actividad().trim().equals("99")) {
                    MensajeriaCliente();
                } else {
                    abrirBandeja();
                }
            }
        });
        btnAdelante.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View arg0) {
                if (indicadorManual == 0)
                    txtElectura.setText("");
                abrirArchivosDeFacturacion();
                avanzarRegistro();
                visualizarInformacionCliente(0);
                if (infoClienteEntrada.gettablaEntradaClientes_Actividad().trim().equals("99")) {
                    pintarChat(R.drawable.chat_msg_si);
                }
                cerrarArchivosFacturacion();
                variables.impresora = "   ";
            }
        });

        btnAtras.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (indicadorManual == 0)
                    txtElectura.setText("");
                abrirArchivosDeFacturacion();
                retrocedeRegistro();
                visualizarInformacionCliente(0);
                if (infoClienteEntrada.gettablaEntradaClientes_Actividad().trim().equals("99")) {
                    pintarChat(R.drawable.chat_msg_si);
                }
                cerrarArchivosFacturacion();
                variables.impresora = "   ";
            }
        });

        btnPrimero.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (indicadorManual == 0)
                    txtElectura.setText("");
                abrirArchivosDeFacturacion();
                irPrimerRegistro();
                visualizarInformacionCliente(0);
                cerrarArchivosFacturacion();
                variables.impresora = "   ";
            }
        });

        btnUltimo.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (indicadorManual == 0)
                    txtElectura.setText("");
                abrirArchivosDeFacturacion();
                irUltimoRegistro();
                visualizarInformacionCliente(0);
                cerrarArchivosFacturacion();
                variables.impresora = "   ";
            }
        });

        // La altura del detalle la reparte el layout (layout_weight); ya no se fija en pixeles.

//        //Ax: detecta si el teclado virtual(softkey) esta presente y aumenta el Scrollview.
//        activityRootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
//            @Override
//
//

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
        }
        // ===== ENVÍO POR API v1 (cola + SincronizacionService) =====
        iniciarSincronizacion();

        // ===== RASTREO GPS (tracking) =====
        try {
            if (getParamsWs() && cadenaURLapi != null && !cadenaURLapi.isEmpty()) {
                int codOperador = 0;
                try {
                    codOperador = Integer.parseInt(lector.trim());
                } catch (NumberFormatException e) {
                    utils.Log(logfile, "[MenuDeLiquidacion] tracking | cod_operador no numérico: " + lector);
                }

                boolean permisoFine = ActivityCompat.checkSelfPermission(
                        this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

                if (codOperador > 0 && permisoFine) {
                    TrackingLocationService.iniciar(this, codOperador, cadenaURLapi);
                } else {
                    utils.Log(logfile, "[MenuDeLiquidacion] tracking no iniciado | codOp="
                            + codOperador + " permisoFine=" + permisoFine);
                }
            } else {
                utils.Log(logfile, "[MenuDeLiquidacion] tracking | getParamsWs() falló o cadenaURLapi vacía");
            }
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion] tracking ERROR -> " + e.getMessage());
        }

        LocationManager locationmanager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        gpsManager = locationmanager;
        gpsListener = new UsarGPS();
        // 1 s / 0 m como siempre: la distancia al predio y la validacion de rango dependen de recibir la
        // posicion aunque el lector este quieto. Se libera en onDestroy (antes nunca se liberaba).
        locationmanager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, gpsListener);
        iniciarEstadoGnss(locationmanager);
        iniciarUbicacionFusionada();
        iniciarPdr();

        if (!locationmanager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            mensajeT("GPS No esta activo", msgLargo);
            encenderEstadoActualGPS = 0;
        }
        View thisview = this.getCurrentFocus();
        if (thisview != null) {
            InputMethodManager inm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            inm.hideSoftInputFromWindow(thisview.getWindowToken(), 0);
        }

        getInfoCel();
        ObtenerDirectorioBackup();
        pintarRed(R.drawable.redactiva);

        imagenPrinter.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!conn) return; //Si se esta conectado

                abrirArchivosDeFacturacion(); //Ax:?

                if (!VariablesGlobales.bDiscoveryStarted) {
                    String conectadoa = "";

                    if (VariablesGlobales.btPrintService.getState() != btPrintFile.STATE_DISCONNECTED && VariablesGlobales.btPrintService.getState() != btPrintFile.STATE_IDLE) {
                        conectadoa = utils.ReadLine(logPrint);
                    }
                    VariablesGlobales.bDiscoveryStarted = true;
                    // Lanza DeviceListActivity para ver dispositivos y escanear

                    Bundle bundlei = new Bundle();
                    bundlei.putString("conectadoa", conectadoa);
                    Intent serverIntent = new Intent(getApplicationContext(), DeviceListActivity.class);
                    serverIntent.putExtras(bundlei);

                    startActivityForResult(serverIntent, VariablesGlobales.REQUEST_CONNECT_DEVICE);
                }
                Log.e("error", "verifica victor 1... " + VariablesGlobales.registroactual);
                infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                visualizarInformacionCliente(0);
                cerrarArchivosFacturacion();
            }
        });

        apagarWifi();
        menuSegunTipo();
        FechaTrabajo.cargar(this);
        if (FechaTrabajo.rige()) {
            mensajeT("Fecha de trabajo " + new SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US).format(FechaTrabajo.hoy())
                    + " (" + TipoOperador.nombre(nivelOperador) + "): no se envía nada al servidor", msgLargo);
        }
        // Respaldo en la tarjeta SD de lo trabajado (.SDA y fotos), cada 10 min en segundo plano.
        com.gselectroCaqueta.sync.RespaldoSd.iniciar(this);
    }// end_onCreate

    // Menu lateral (reemplaza el Spinner "MENU..."), como en la app de Lecturas.
    private androidx.drawerlayout.widget.DrawerLayout drawerLayout;

    /** Cerrar automático no lo ve el lector (nivelOperador se conoce después de armar el menú). */
    private void menuSegunTipo() {
        com.google.android.material.navigation.NavigationView nav =
                (com.google.android.material.navigation.NavigationView) findViewById(R.id.nav_view);
        if (nav == null) return;
        android.view.MenuItem cerrar = nav.getMenu().findItem(R.id.nav_cerrar_automatico);
        if (cerrar != null) cerrar.setVisible(TipoOperador.esPrivilegiado(nivelOperador));
    }

    private void configurarMenuLateral() {
        drawerLayout = (androidx.drawerlayout.widget.DrawerLayout) findViewById(R.id.drawer_layout);
        com.google.android.material.navigation.NavigationView nav =
                (com.google.android.material.navigation.NavigationView) findViewById(R.id.nav_view);
        View btnMenu = findViewById(R.id.btnMenu);
        // Solo se abre con el boton: un deslizamiento desde el borde derecho competiria con el gesto
        // "atras" del sistema y con las teclas 3/6/9/OK pegadas al borde.
        drawerLayout.setDrawerLockMode(androidx.drawerlayout.widget.DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(androidx.core.view.GravityCompat.END));
        View btnBarras = findViewById(R.id.btnBarras);
        if (btnBarras != null) btnBarras.setOnClickListener(v -> iniciarBusquedaPorBarras());
        nav.setNavigationItemSelectedListener(item -> {
            drawerLayout.closeDrawer(androidx.core.view.GravityCompat.END);
            if (item.getItemId() == R.id.nav_buscar_barras) {
                drawerLayout.postDelayed(this::iniciarBusquedaPorBarras, 220);
                return false;
            }
            if (item.getItemId() == R.id.nav_galeria_fotos) {
                // Galeria de fotos (bloque D): ver, borrar las no enviadas y anular las enviadas (con supervisor).
                drawerLayout.postDelayed(() -> startActivity(new Intent(this, GaleriaFotos.class)), 220);
                return false;
            }
            int opcion = opcionDeMenuLateral(item.getItemId());
            if (opcion > 0) {
                code.setLength(0);
                // Tras cerrar el menu, para que dialogos y pantallas no compitan con la animacion.
                drawerLayout.postDelayed(() -> opcionMenu(opcion), 220);
            }
            return false; // sin item "marcado": es un menu de acciones
        });
    }

    /** Item del menu lateral -> numero de opcionMenu() (los mismos del Spinner anterior). */
    private static int opcionDeMenuLateral(int itemId) {
        if (itemId == R.id.nav_anomalia) return 1;
        if (itemId == R.id.nav_reimprimir) return 2;
        if (itemId == R.id.nav_anterior_predio) return 3;
        // nav_novedad (opcion 4, novedades de Caqueta) se quito del menu: EBSA no usa novedades.
        if (itemId == R.id.nav_digitos) return 5;
        if (itemId == R.id.nav_buscar) return 6;
        if (itemId == R.id.nav_habilitar_impresora) return 7;
        if (itemId == R.id.nav_asociar_impresora) return 8;
        if (itemId == R.id.nav_preimpreso) return 9;
        if (itemId == R.id.nav_estadistica) return 10;
        if (itemId == R.id.nav_foto) return 11;
        if (itemId == R.id.nav_utilidades) return 12;
        if (itemId == R.id.nav_enviar_facturacion) return 13;
        if (itemId == R.id.nav_reenvio) return 14;
        if (itemId == R.id.nav_no_enviadas) return 15;
        if (itemId == R.id.nav_liquidacion_automatica) return 16;
        if (itemId == R.id.nav_cerrar_automatico) return 28;
        if (itemId == R.id.nav_enviar_fotos) return 17;
        if (itemId == R.id.nav_wifi) return 18;
        if (itemId == R.id.nav_mapa) return 19;
        if (itemId == R.id.nav_envio_registros) return 20;
        if (itemId == R.id.nav_volver) return 21;
        if (itemId == R.id.nav_ocr) return 22;
        if (itemId == R.id.nav_contenedor) return 23;
        if (itemId == R.id.nav_nota_retenida) return 24;
        if (itemId == R.id.nav_novedad_medidor) return 25;
        if (itemId == R.id.nav_mensajes) return 26;
        if (itemId == R.id.nav_mensaje_oficina) return 27;
        return 0;
    }

    // GPS de la pantalla (coordenada de la factura y distancia al predio). Campos para poder liberarlo.
    private LocationManager gpsManager;
    private LocationListener gpsListener;

    /**
     * Ubicacion fusionada de Google (la misma del seguimiento): satelites + wifi + red celular. Dentro de una casa o
     * bajo techo, donde el GPS solo no consigue posicion, sigue dando punto; sin internet funciona con los satelites.
     * El GPS satelital sigue registrado aparte: su hora es la que usa el control de reloj (ControlEntornoTerminal).
     */
    private FusedLocationProviderClient ubicacionFusionada;
    private LocationCallback callbackUbicacion;
    /** Posicion mas vieja que esto no se usa ni se envia: es la de otra cuenta. */
    private static final long EDAD_MAXIMA_POSICION_MS = 2L * 60L * 1000L;
    /** elapsedRealtime del fix que esta en pantalla (GPS o fusionada); 0 = ninguno en esta sesion. */
    private long ultimaPosicionRecibidaMs = 0L;
    /** Arbitraje GPS / red, ultima conocida y calidad de la posicion (proyecto GPS, fases 0 y 1). */
    private final PosicionCalidad posicionCalidad = new PosicionCalidad();
    /** Calidad de la posicion de la lectura que se esta guardando: viaja en el objeto gps de la liquidacion. */
    private java.util.Map<String, Object> calidadGpsLectura;
    private android.location.GnssStatus.Callback callbackGnss;

    /** Navegacion por pasos (fase 2): una instancia por proceso, conserva el ancla al salir y volver. */
    private PdrMotor pdrMotor;
    private Location ultimaMostrada;
    /** Sin GPS ni red no llegan callbacks: cada 2 s se vuelve a arbitrar (la estimacion por pasos avanza). */
    private final Runnable refrescoPosicion = new Runnable() {
        @Override
        public void run() {
            try {
                Location e = posicionCalidad.elegir();
                if (e != null && e != ultimaMostrada && PosicionCalidad.esPdr(e)) {
                    ultimaMostrada = e;
                    muestraPosicionActual(e);
                }
            } catch (Exception ex) {
                utils.Log(logfile, "[MenuDeLiquidacion]refrescoPosicion -> " + ex);
            }
            handlerPosicion.postDelayed(this, 2000L);
        }
    };
    private final Handler handlerPosicion = new Handler(android.os.Looper.getMainLooper());

    private void iniciarPdr() {
        try {
            pdrMotor = PdrMotor.de(this);
            pdrMotor.iniciar();
            posicionCalidad.usarPdr(pdrMotor);
            handlerPosicion.removeCallbacks(refrescoPosicion);
            handlerPosicion.postDelayed(refrescoPosicion, 2000L);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]iniciarPdr -> " + e.getMessage());
        }
    }

    /** Un fix nuevo (GPS o fusionado): se arbitra y se muestra el elegido. Nunca tumba la pantalla. */
    private void recibirPosicion(Location loc) {
        try {
            posicionCalidad.alimentar(loc);
            Location elegida = posicionCalidad.elegir();
            if (elegida != null) {
                ultimaMostrada = elegida;
                muestraPosicionActual(elegida);
            }
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]recibirPosicion -> " + e);
        }
    }

    /** Satelites usados en el fix (no los visibles): dato de calidad para gps_satelites_usados. */
    private void iniciarEstadoGnss(LocationManager lm) {
        if (lm == null || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        try {
            callbackGnss = new android.location.GnssStatus.Callback() {
                @Override
                public void onSatelliteStatusChanged(android.location.GnssStatus status) {
                    int usados = 0;
                    for (int i = 0; i < status.getSatelliteCount(); i++) {
                        if (status.usedInFix(i)) usados++;
                    }
                    posicionCalidad.satelitesUsados(usados);
                }
            };
            lm.registerGnssStatusCallback(callbackGnss, new Handler(android.os.Looper.getMainLooper()));
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]iniciarEstadoGnss -> " + e.getMessage());
            callbackGnss = null;
        }
    }

    /** Coordenada como texto del plano (maximo 16 caracteres, igual que coorTemp*). */
    private static String coordenadaTexto(double v) {
        String t = String.valueOf(v);
        return t.length() > 16 ? t.substring(0, 16) : t;
    }

    /** Coordenada leida de texto sin excepciones: un texto invalido equivale a "sin coordenada" (0). */
    private static double coordenadaSegura(String x) {
        if (x == null) return 0;
        try {
            double v = Double.parseDouble(x.trim().replace(",", "."));
            return Double.isNaN(v) || Double.isInfinite(v) ? 0 : v;
        } catch (Exception e) {
            return 0;
        }
    }

    private void iniciarUbicacionFusionada() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        try {
            ubicacionFusionada = LocationServices.getFusedLocationProviderClient(this);
            LocationRequest solicitud = LocationRequest.create()
                    .setInterval(2000)
                    .setFastestInterval(1000)
                    .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
            callbackUbicacion = new LocationCallback() {
                @Override
                public void onLocationResult(LocationResult resultado) {
                    if (resultado == null) return;
                    Location loc = resultado.getLastLocation();
                    if (loc == null) return;
                    recibirPosicion(loc); // arbitraje GPS / red; nunca tumba la liquidacion
                }
            };
            ubicacionFusionada.requestLocationUpdates(solicitud, callbackUbicacion, android.os.Looper.getMainLooper());
        } catch (Exception e) {
            // Sin servicios de Google: queda solo el GPS satelital, como antes.
            utils.Log(logfile, "[MenuDeLiquidacion]iniciarUbicacionFusionada() " + e.getMessage());
            ubicacionFusionada = null;
        }
    }

    /** Hay una posicion de los ultimos 2 minutos. */
    private boolean posicionVigente() {
        return ultimaPosicionRecibidaMs > 0
                && android.os.SystemClock.elapsedRealtime() - ultimaPosicionRecibidaMs <= EDAD_MAXIMA_POSICION_MS;
    }

    @Override
    protected void onDestroy() {
        com.gselectroCaqueta.sync.RespaldoSd.detener(this);
        if (linterna != null) {
            linterna.liberar();
            linterna = null;
        }
        if (ubicacionFusionada != null && callbackUbicacion != null) {
            try {
                ubicacionFusionada.removeLocationUpdates(callbackUbicacion);
            } catch (Exception e) {
                utils.Log(logfile, "[MenuDeLiquidacion]onDestroy() ubicacion -> " + e.getMessage());
            }
            callbackUbicacion = null;
        }
        handlerPosicion.removeCallbacks(refrescoPosicion);
        if (pdrMotor != null) pdrMotor.detener(); // el ancla queda: al volver se retoma con el hueco sumado al error
        if (gpsManager != null && callbackGnss != null) {
            try {
                gpsManager.unregisterGnssStatusCallback(callbackGnss);
            } catch (Exception e) {
                utils.Log(logfile, "[MenuDeLiquidacion]onDestroy() gnss -> " + e.getMessage());
            }
            callbackGnss = null;
        }
        if (gpsManager != null && gpsListener != null) {
            try {
                gpsManager.removeUpdates(gpsListener);
            } catch (Exception e) {
                utils.Log(logfile, "[MenuDeLiquidacion]onDestroy() gps -> " + e.getMessage());
            }
            gpsListener = null;
        }
        bitacoraTiempos.vaciar();
        super.onDestroy();
        try {
            TrackingLocationService.detener(this);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]onDestroy() tracking -> " + e.getMessage());
        }
        // Termina de despachar lo pendiente y se detiene solo (no se corta un envío en curso).
        SincronizacionService.alSalir();
    }

    @Override
    public void onClick(View view) {
        String cadena = sparseArray.get(view.getId());
        // Primer digito de la lectura: se despierta la impresora mientras el tecnico termina de digitar
        // (la primera factura tras un rato sin imprimir esperaba ~2 s a que la ZQ520 saliera del ahorro).
        if (code.length() == 0 && VariablesGlobales.habilitadaimpresora == 1 && indicadorManual == 0) {
            ColaImpresion.despertar(VariablesGlobales.btPrintService);
        }
        code.append(cadena);
        txtElectura.setText(code);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(androidx.core.view.GravityCompat.END)) {
            drawerLayout.closeDrawer(androidx.core.view.GravityCompat.END);
            return;
        }
        if (bloqueadoPorFotoPendiente()) return;
        try {
            if (myThread.isAlive()) {
                myThread.interrupt();
            }
        } catch (Exception ex) {
            salirse = true;
        }
        finish();
    }

    private boolean MensajeriaCliente() {//Ax: MENSAJERIA ESPECIAL
        String Mensaje = infoClienteEntrada.gettablaEntradaClientes_Informacionadicional().trim();

        DialogosLectura.builder(this)
                .setTitle("Mensaje programado")
                .setMessage(Mensaje)
                .setPositiveButton("Entendido", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setNeutralButton("Ver bandeja", (dialog, which) -> abrirBandeja())
                .show();

        return true;
    }
//    @Override
//
//

    public void openKeyboard(View v) {
        mKeyboardView.setVisibility(View.VISIBLE);
        mKeyboardView.setEnabled(true);
        if (v != null)
            ((InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    private KeyboardView.OnKeyboardActionListener mOnKeyboardActionListener = new KeyboardView.OnKeyboardActionListener() {
        @Override
        public void onKey(int primaryCode, int[] keyCodes) {
        }

        @Override
        public void onPress(int arg0) {
        }

        @Override
        public void onRelease(int primaryCode) {
            playSound(primaryCode);
            switch (primaryCode) {
                case -1:
                    int posCursor = txtElectura.getSelectionStart();
                    if (posCursor > 0) {
                        txtElectura.setText(txtElectura.getText().delete(posCursor - 1, posCursor));
                        txtElectura.setSelection(posCursor - 1);
                    }
                    break;
                case 100: //Ax: Enter
                    txtLecturaActualKeyPress(5);

                    break;
                default:
                    if (medidorCero) {
                        txtLecturaActualKeyPress(0);
                    } else {
                        int posCurs0r = txtElectura.getSelectionStart();
                        if (posCurs0r != txtElectura.length()) {
                            txtElectura.getText().insert(txtElectura.getSelectionStart(), "" + primaryCode);
                            txtElectura.setSelection(posCurs0r + 1);
                        } else {
                            txtElectura.setText(txtElectura.getText().toString() + primaryCode);
                            txtElectura.setSelection(txtElectura.length());//Ax: Coloca el cursor al final
                        }
                    }
                    break;
            }
        }

        @Override
        public void onText(CharSequence text) {
        }

        @Override
        public void swipeDown() {
        }

        @Override
        public void swipeLeft() {
        }

        @Override
        public void swipeRight() {
        }

        @Override
        public void swipeUp() {
        }
    };

    private void playSound(int keyCode) {
        audiom = (AudioManager) getSystemService(AUDIO_SERVICE);

        switch (keyCode) {
            case -1:
                audiom.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_UP, 1f);
                break;
            case 100:
                audiom.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID, 1f);
                break;
            default:
                audiom.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 1f);
        }
    }

    public void esNulo() {
        try {
            Log.e("TAG NULO", "Entra a nulo");
            CrudifNull crudifNull = bDifNull.obtenerdatabyid(1);
            filaseleccionada = Integer.parseInt(crudifNull.getFila());
            if (filaseleccionada > 0) {
                VariablesGlobales.registroactual = filaseleccionada;
            }
            variables.setGlobaloperario(crudifNull.getOperario());
            tomarLector();
            lector = crudifNull.getOperario();
            lector = variables.getGlobaloperario();
            terminalImei = crudifNull.getImei().trim();
            serialPDA = terminalImei;
            terminal = terminalImei;
            impresora = crudifNull.getImpresora();
            VariablesGlobales.directorioactual = CarpetaApp.base(crudifNull.getPath());
            nivelOperador = crudifNull.getNivelOperador();

            Log.e("TAG ESNULO", "fila " + filaseleccionada);
            Log.e("TAG ESNULO", "operario " + lector);
            Log.e("TAG ESNULO", "terminal " + terminal);
            Log.e("TAG ESNULO", "impresora " + impresora);
            Log.e("TAG ESNULO", "path " + VariablesGlobales.directorioactual);
            Log.e("TAG ESNULO", "nivelOperador " + nivelOperador);
        } catch (Exception e) {
            Log.e("TAG ESNULO", String.valueOf(e));
        }
    }

    private boolean verificarConfSistema(String fechasis) {//96330325
        boolean airplane_conex, date_act;
        try {
            // - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -
            airplane_conex = Settings.System.getInt(this.getContentResolver(), Settings.Global.AIRPLANE_MODE_ON, 0) != 0;

            SimpleDateFormat ftsis = new SimpleDateFormat("dd/MM/yyyy");
            Date datesis = ftsis.parse(fechasis);
            date_act = new Date().after(datesis);
            Log.e("INFO", "airplane_conex: " + airplane_conex + " | date_act: " + date_act);
            if (airplane_conex && !date_act) {// Modo avion esta encendido y la fecha del sistema esta atrazada frente a la del proceso
                msg_val = "El modo avion se encuentra activo y la fecha del sistema esta desactualizada, comuniquese con el supervisor";
                return false;
            }
            if (airplane_conex) {// Modo avion esta encendido
                msg_val = "El modo avion se encuentra activo, comuniquese con el supervisor";
                return false;
            }
            if (!date_act) {// La fecha del sistema esta atrazada frente a la del proceso
                msg_val = "La fecha del sistema esta desactualizada, comuniquese con el supervisor";
                return false;
            }
            return true;
        } catch (Exception ex) {
            Log.e("ERROR", "verificarConfSistema() | Error -> " + ex.getMessage());
            msg_val = "Error al verificar las variables del sistema por favor comuniquese con el supervisor";
            utils.Log(logfile, "[MenuDeLiquidacion] verificarConfSistema() | Error -> " + ex.getMessage());
            return false;
        }
    }

    public static String getPhoneHour() {
        Date dt = new Date();
        SimpleDateFormat df = new SimpleDateFormat("HH:mm:ss");
        String formatteHour = df.format(dt.getTime());
        return formatteHour;
    }

    public void startBarCodeReader(boolean delMeenu, String contador) { //Booleano indica si viene llamado desde menu

        if (usarScannerHardware.equals("PA700") || usarScannerHardware.equals("KT40Q")) {
            scannerTechData(delMeenu, contador);
            return;
        }

        try {
            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);//ONE_D_CODE_TYPES
            integrator.setPrompt("CAPTURAR CODIGO DE BARRAS");
            integrator.setCameraId(0);  // Use a specific camera of the device
            integrator.setBeepEnabled(false);
            integrator.initiateScan();
        } catch (Exception ex) {
            verificaBarras = false;
            utils.Log(logfile, "[MenuDeLiquidacion]startBarCodeReader(); " + ex.getMessage());
        }
    }

    private void scannerTechData(boolean delMeenu, String contador) { //Usar el scaneer de td

        try {
            switch (usarScannerHardware) {
                case "PA700":
                    Bundle bundle = new Bundle();
                    bundle.putBoolean("menu", delMeenu);
                    bundle.putString("contador", contador);
                    Intent scan = new Intent(this, ModuloEscanerHardware.class);
                    scan.putExtras(bundle);
                    startActivityForResult(scan, SCANNER_TECHDATA_REQUEST_CODE);
                    break;
                case "KT40Q":
                    Intent scan2 = new Intent(this, ModuloScannerKT40Q.class);
                    startActivityForResult(scan2, SCANNER_TECHDATA_REQUEST_CODE);
                    break;
            }
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]scannerTechData(); " + ex.getMessage());
        }
    }

    public void verificaBarrasRural(String barras) {
        try {
            verificaBarras = false;

            if (barras.length() >= 40) {
                File f = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/BARRASLEIDAS.SDA");
                String Cadena = verificaBarrasCuenta + ";" + String.format("%1$-60s", barras.trim()) + ";\r\n";

                utils.EscribirLinea(f, Cadena);
            } else {
                mensajeT("LECTURA DE SCANER NO VALIDO O\n NO CORRESPONDE A LA ESTRUCTURA", msgLargo);
            }
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]verificaBarrasRural(); " + ex.getMessage());
        }
        verificaBarrasCuenta = "";
    }

    //Ax: trata de obtener la carpeta de Backup en otra SD, sino en otras rutas
    private void ObtenerDirectorioBackup() {
        try {
            String carpetas = Ciclo + Municipio + Seccion + Division;

            if (carpetas.trim().length() == 0) {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM_dd_HH_mm_ss");
                carpetas = simpleDateFormat.format(new Date());
            }

            VariablesGlobales.directorioBackUp = VariablesGlobales.directorioactual + "/DCIM/SIMFABACKUP/" + carpetas + "/";

            File file = new File(VariablesGlobales.directorioBackUp);
            if (!file.exists()) file.mkdirs();

            File filetest = new File(VariablesGlobales.directorioBackUp + "FILETEST.SDA");

            if (!filetest.exists()) {
                if (!utils.EscribirLinea(filetest, carpetas)) { //Ax: si falla la escritura el backup cambia  TODO: usar clase que escribe en SD
                    VariablesGlobales.directorioBackUp = VariablesGlobales.directorioactual + "/DATOSDESALIDA/BACKUP/";
                    new File(VariablesGlobales.directorioBackUp).mkdirs();
                }
            }
            metodo = "comprobarBorradoBackup";
            TaskHelper.execute(new AsyncCallWS(), metodo);
        } catch (Exception e) {
            VariablesGlobales.directorioBackUp = VariablesGlobales.directorioactual + "/DATOSDESALIDA/BACKUP/";
            utils.Log(logfile, "[ObtenerDirectorioBackup()]: Error: " + e);
        }
    }

    private void menuDeLiquidacionLoad() {
        tiempoInactivolaImpresora = 0;

        try {
            if (VariablesGlobales.totalprediosnofacturados == 0) {
                btnUltimo.setEnabled(false);
                btnPrimero.setEnabled(false);
                btnAdelante.setEnabled(false);
                btnAtras.setEnabled(false);
            }
            File file = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/NOMBRE");
            RandomAccessFile rFile = new RandomAccessFile(file, "r");
            byte[] byteArray;
            int fileSize = (int) rFile.length();
            byteArray = new byte[fileSize];
            rFile.readFully(byteArray, 0, fileSize);
            rutaCargadaPDA = new String(byteArray);

            variables.setNombregeneral(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/GENERAL.TXT");
            rutaCargadaPDA = rutaCargadaPDA.substring(4, 12);
            rFile.close();

            VariablesGlobales.setActivarcamarafotografica(1);
            abrirArchivosPrincipales();
            if (errorFormatoRuta != null) {
                // Un plano con otra longitud de registro: ya se aviso (avisarFormatoRuta) y no se liquida nada.
                return;
            }

            txtElectura.setEnabled(true);

            cambiarValoresimpresion();

            limpiarMedidores();

            abrirArchivosDeFacturacion();
            infoRegistroEntrada.lectura_TablaRegistroDeEntrada(1);
            infoClienteEntrada.lectura_TablaEntradaClientes(1);
            VariablesGlobales.setTipoDeRuta(infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim());//tipo de ruta se saca aqui ya que en acceso no se hizo
            //nombre del archivo backup
            nombreBackup = String.format("%1$4s", infoClienteEntrada.gettablaEntradaClientes_Ciclo().trim()).replace(" ", "0") + String.format("%1$3s", infoClienteEntrada.gettablaEntradaClientes_Municipio().trim()).replace(" ", "0")
                    + String.format("%1$4s", infoClienteEntrada.gettablaEntradaClientes_anio().trim()).replace(" ", "0") + String.format("%1$2s", infoClienteEntrada.gettablaEntradaClientes_mes().trim()).replace(" ", "0");

            if (infoClienteEntrada.gettablaEntradaClientes_Actividad().trim().equals("99")) {
                pintarChat(R.drawable.chat_msg_si);
            }
            cerrarArchivosFacturacion();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            mensajeT("Error en menuDeLiquidacionLoad " + e.getMessage(), msgLargo);
            utils.Log(logfile, "[menuDeLiquidacionLoad()]: Error: " + e);
        } catch (IOException e) {
            e.printStackTrace();
            mensajeT("Error en menuDeLiquidacionLoad " + e.getMessage(), msgLargo);
            utils.Log(logfile, "[menuDeLiquidacionLoad()]: Error: " + e);
        }

        File file = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/VALIDADORIMPRESION.SDA");
        if (file.exists()) {
            try {
                RandomAccessFile rFile = new RandomAccessFile(file, "r");
                byte[] byteArray;
                int fileSize = (int) rFile.length();
                byteArray = new byte[fileSize];
                rFile.readFully(byteArray, 0, fileSize);
                String datoLeido = new String(byteArray);
                rFile.close();

                // "CUENTA(10);APUNTADOR(6)". Tras un apagon puede quedar corto o lleno de ceros: antes
                // substring/parse reventaban en cada arranque. Si no es valido o no es de esa cuenta, se borra.
                int apuntadorValidador = validadorImpresionValido(datoLeido);
                if (apuntadorValidador > 0) {
                    mensajeT("Existe un Registro sin procesar se Inicia Proceso de Liquidacion" + datoLeido, msgMedio);

                    proseguirLiquidacion(datoLeido.substring(0, 10), apuntadorValidador);
                } else {
                    if (datoLeido != null && !datoLeido.equals("")) {
                        utils.Log(logfile, "[menuDeLiquidacionLoad()] VALIDADORIMPRESION.SDA invalido (" + fileSize + " bytes), se borra: "
                                + datoLeido.replace('\0', '0'));
                    }
                    file.delete();
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
                mensajeT("Error en menuDeLiquidacionLoad " + e.getMessage(), msgLargo);
                utils.Log(logfile, "[menuDeLiquidacionLoad()]: Error: " + e);
            } catch (IOException e) {
                e.printStackTrace();
                mensajeT("Error en menuDeLiquidacionLoad " + e.getMessage(), msgLargo);
                utils.Log(logfile, "[menuDeLiquidacionLoad()]: Error: " + e);
            }
        }
    }

    /**
     * Apuntador (registro de REGISTRO.TXT) guardado en VALIDADORIMPRESION.SDA, o 0 si el contenido no es valido:
     * corto, con ceros, sin numero, fuera de rango o de otra cuenta que la de ese registro.
     */
    private int validadorImpresionValido(String dato) {
        try {
            if (dato == null || dato.length() < 17 || dato.charAt(10) != ';' || dato.indexOf('\0') >= 0) return 0;
            String cuenta = dato.substring(0, 10).trim();
            int apuntador = Integer.parseInt(dato.substring(11, 17).trim());
            if (cuenta.isEmpty() || apuntador < 1) return 0;
            abrirArchivosDeFacturacion();
            try {
                if (apuntador > infoRegistroEntrada.getTotal_TablaRegistroDeEntrada()) return 0;
                infoRegistroEntrada.lectura_TablaRegistroDeEntrada(apuntador);
                String enRegistro = infoRegistroEntrada.gettablaRegistroDeEntrada_CUENTA();
                if (enRegistro == null) return 0;
                // misma cuenta sin importar ceros a la izquierda
                return enRegistro.trim().replaceFirst("^0+(?=.)", "").equals(cuenta.replaceFirst("^0+(?=.)", "")) ? apuntador : 0;
            } finally {
                cerrarArchivosFacturacion();
            }
        } catch (RuntimeException e) {
            utils.Log(logfile, "[menuDeLiquidacionLoad()] VALIDADORIMPRESION.SDA: " + e);
            return 0;
        }
    }

    private void proseguirLiquidacion(String cuenta, Integer apuntador) {
        try {
            // realizar lo de reimpresion de la cuenta y el envio de una ves tambien
            int alterno;
            abrirArchivosDeFacturacion();
            for (; ; ) {
                alterno = VariablesGlobales.registroactual;
                VariablesGlobales.registroactual = apuntador;

                leerInformacionUsuario(1);
                visualizarInformacionCliente(0);
                if (!infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("L")
                        && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("N")
                        && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E")) {
                    procesoDeLiquidacionEImpresion(1);
                }
                break;
            }

            if (!infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("L")
                    && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("N")
                    && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E")) {
                if (infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim().equals("IC")) {
                    leerInformacionUsuario(3);

                    nroContador1 = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador();//.gettablaRegistroDeEntrada_NROCONTADOR();
                    TipoEnergia1 = infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia();
                    //[enerca] idContador1 = infoRegistroEntrada.gettablaRegistroDeEntrada_contador();
                    lecturaTomada1 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();
                    causadenolectura1 = String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
                    intentos1 = infoRegistroSalida.gettablaRegistroSalida_INTENTOS();
                    lecturaModificada11 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim());
                    lecturaModificada21 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim());
                    digitos1 = String.format("%1$1s", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos());//.gettablaRegistroDeEntrada_Digitos().trim());
                    criticaPDA1 = infoRegistroSalida.gettablaRegistroSalida_LEIDO();
                    lecturaAnterior1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior();//.gettablaRegistroDeEntrada_LECTURAANTERIOR();
                    if (indicadorManual == 0)
                        mensajeT("Esta cuenta es un Cliente IC", msgCorto);

                    nroContador2 = "";
                    idContador2 = "";
                    lecturaTomada2 = "";
                    causadenolectura2 = "";
                    intentos2 = "";
                    lecturaModificada12 = "";
                    lecturaModificada22 = "";
                    digitos2 = "";
                    criticaPDA2 = "";
                    lecturaAnterior2 = "";
                } else {
                    procesoDeLiquidacionEImpresion(0);
                }
            } else {
                if (infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim().equals("IC")) {
                    leerInformacionUsuario(3);
                    nroContador1 = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador();//.gettablaRegistroDeEntrada_NROCONTADOR();
                    TipoEnergia1 = infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia();
                    //[enerca] idContador1 = infoRegistroEntrada.gettablaRegistroDeEntrada_contador();
                    lecturaTomada1 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();
                    causadenolectura1 = String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
                    intentos1 = infoRegistroSalida.gettablaRegistroSalida_INTENTOS();
                    lecturaModificada11 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim());
                    lecturaModificada21 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim());
                    digitos1 = String.format("%1$2s", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos()); //.gettablaRegistroDeEntrada_Digitos().trim());
                    criticaPDA1 = infoRegistroSalida.gettablaRegistroSalida_LEIDO();
                    lecturaAnterior1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior();//.gettablaRegistroDeEntrada_LECTURAANTERIOR();

                    if (indicadorManual == 0)
                        mensajeT("Esta cuenta es un Cliente IC", msgCorto);

                    nroContador2 = "";
                    idContador2 = "";
                    lecturaTomada2 = "";
                    causadenolectura2 = "";
                    intentos2 = "";
                    lecturaModificada12 = "";
                    lecturaModificada22 = "";
                    digitos2 = "";
                    criticaPDA2 = "";
                    lecturaAnterior2 = "";
                }
            }

            apuntadortarifaCT = 0;
            apuntadortarifareactiva = 0;

            // Ya no se copia CO_COBRO.SDA completo a CO_COBROHILOS.SDA: el hilo de envio lee CO_COBRO.SDA
            // en solo lectura (ver EnviarAlServidorFacturacion).
            envioFacturacionHilos();

            limpiarMedidores();

            variables.impresora = "   ";
            ultimaCriticaLectura = "  ";
            VariablesGlobales.ultimaNovedad = "0000";

            valor_energia = "0";
            valor_alumbradopublico = "0";

            VariablesGlobales.registroactual = alterno;
            leerInformacionUsuario(1);
            visualizarInformacionCliente(0);
            cerrarArchivosFacturacion();

            File file = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/VALIDADORIMPRESION.SDA");
            file.delete();
        } catch (Exception ex) {
            mensajeT("Error en proseguirLiquidacion " + ex.getMessage(), msgLargo);
            utils.Log(logfile, "proseguirLiquidacion(): Error: " + ex);
        }
    }

    private void envioFacturacionHilos() {
        if (ConfigSync.modoRest(this)) {
            // API v1: lo liquidado ya está en la cola (encolarLiquidacion); ENVIOSGPRS.SDA queda de respaldo
            // para POST /api/v1/liquidaciones/planos.
            SincronizacionService.solicitar(this);
            return;
        }

        String nuevoEnviosGprsda = VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA";
        String EnviosGprsda = VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOSGPRS.SDA";
        File file_nuevoEnviosGprsda = new File(nuevoEnviosGprsda);
        File file_EnviosGprsda = new File(EnviosGprsda);
        Log.e("errorse", "entra a envioFacturacionHilos " + procesandoenvioenHilos);
        try {
            if (procesandoenvioenHilos == 0) {
                if (!file_nuevoEnviosGprsda.exists()) {
                    if (file_EnviosGprsda.exists()) {
                        file_EnviosGprsda.renameTo(file_nuevoEnviosGprsda);//Ax: aqui  borra file_EnviosGprsda
                    } else {
                        return;
                    }
                } else {
                    if (file_EnviosGprsda.exists())
                        GuardarEnvioHilos();
                }

                try {
                    if (procesandoenvioenHilos_chat) {
                        contadorChat = 0;
                        taskChat.cancel(true);
                        //matar
                    }
                    Log.e("errorse", "ENVIARFACTURACIONCOLECCION ");
                    metodo = "ENVIARFACTURACIONCOLECCION"; //Ax: esta parte de la facturacion en hilos es manejeda en una tarea paralela
                    TaskHelper.execute(new AsyncCallWS(), metodo);
                } catch (Exception exc) {
                    Log.e("errorse", "error hilos " + exc.getMessage());
                    utils.Log(logfile, "[MenuDeLiquidacion]envioFacturacionHilos, Facturacion " + infoClienteEntrada.gettablaEntradaClientes_Cuenta() + " / " + exc.toString());
                }
            } else {
                mensajeT("El sistema esta en proceso de envio de datos por HILOS al servidor,\n No se permite realizar este proceso", msgMedio);
            }
        } catch (Exception exc1) {
            utils.Log(logfile, "[MenuDeLiquidacion]envioFacturacionHilos, Facturacion error moviendo archivos" + infoClienteEntrada.gettablaEntradaClientes_Cuenta() + " / " + exc1.toString());
        }
    }

    //creacion de copia de envio a envio hilos
    private void GuardarEnvioHilos() { //Ax: comprobar si escribe bien
        String envioGPRSerial = VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA"; //Ax: si tiene datos,escribe ultima linea
        String envioGPRS = VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOSGPRS.SDA";//Ax. lo que ahy aqui lo escribe en el de arriba

        File file_envioGPRS = new File(envioGPRS);

        try {
            if (!utils.CrearCopiaSin(envioGPRS, envioGPRSerial)) { //sin sobreescribir
                mensajeT("No se crea copia de envioGPRSerial", msgCorto);//To do trow
                if (file_envioGPRS.length() >= 4) {
                    // Hay datos y no quedaron copiados: NO se borra el original.
                    utils.Log(logfile, "[MenuDeLiquidacion] GuardarEnvioHilos; no se copio " + envioGPRS + ", se conserva");
                    return;
                }
            }
            file_envioGPRS.delete(); // solo cuando la copia ya esta en disco (CrearCopiaSin sincroniza)
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion] GuardarEnvioHilos; " + e.getMessage());
            mensajeT("Error en GuardarEnvioHilos " + e.getMessage(), msgLargo);
            return;
        }
    }

    private void EnviarFacturacionColeccion() {
        Log.e("errorse", "entra a EnviarFacturacionColeccion");
        if (indicadorManual == 0) {
            if (procesandoenvioenHilos == 0) {
                procesandoenvioenHilos = 1;
                while (true) {
                    try {
                        EnviarAlServidorFacturacion();
                    } catch (Exception mens) {
                        utils.Log(logfile, "[MenuDeLiquidacion]envioFacturacionHilos, EnviarFacturacionColeccion " + infoClienteEntrada.gettablaEntradaClientes_Cuenta() + " / " + mens.toString());
                    }
                    procesandoenvioenHilos = 0;
                    try {
                        Thread.sleep(100);
                    } catch (Exception e) {
                    }
                    break;
                }
            }
        }
        return;// RespuestaProceso;
    }

    public void CrearArchivoEnvio(String ArchivoNombre) {
        try {
            File Archivo = new File(ArchivoNombre);

            if (!Archivo.exists()) {
                mensajeT("No existe el archivo de envio", msgMedio);
            }
            File ArchivoEnv = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOPART" + serialPDA + ".SDA");
            if (!ArchivoEnv.exists()) {
                ArchivoEnv.createNewFile();
            }
            File CopiaGPRS = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/COPIAGPRS" + serialPDA + ".SDA");
            if (!CopiaGPRS.exists()) {
                CopiaGPRS.createNewFile();
            }

            // Latin-1 de punta a punta (1 byte = 1 caracter): FileReader/OutputStreamWriter usaban UTF-8 y
            // cambiaban los bytes de las tildes y la Ñ, descuadrando los registros de longitud fija.
            BufferedReader reader = new BufferedReader(new java.io.InputStreamReader(new java.io.FileInputStream(ArchivoNombre), java.nio.charset.StandardCharsets.ISO_8859_1));
            String linea = "";
            String dato;
            int cont = 0;
            int maximoregs = parseStringToInteger(variables.maximoregaenviar.trim());
            FileOutputStream fosEnv = new FileOutputStream(ArchivoEnv);
            FileOutputStream fosCopia = new FileOutputStream(CopiaGPRS);
            OutputStreamWriter osw = new OutputStreamWriter(fosEnv, java.nio.charset.StandardCharsets.ISO_8859_1);
            OutputStreamWriter osw1 = new OutputStreamWriter(fosCopia, java.nio.charset.StandardCharsets.ISO_8859_1);

            while ((linea = reader.readLine()) != null) {
                dato = linea + "\r\n";
                cont++;
                if (cont <= maximoregs) {
                    osw.write(dato);
                }
                if (cont > maximoregs) {
                    osw1.write(dato);
                }
            }
            osw.flush();
            fosEnv.getFD().sync(); // en disco antes de borrar el original
            osw.close();
            osw1.flush();
            fosCopia.getFD().sync();
            osw1.close();
            reader.close();

            if (Archivo.exists()) {
                Archivo.delete();
                File Original = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA");
                ArchivoEnv.renameTo(Original);
            }
        } catch (Exception e) {
            Log.e("Tag", "CrearArchivoEnvio|Error: " + e);
            utils.Log(logfile, "CrearArchivoEnvio()| Error:" + e);
        }
    }

    //este es la realidad del envio de la informacion al servidor toda la facturacion
    private void EnviarAlServidorFacturacion() { //7800
        try {
            Log.e("errorse", "entra a EnviarAlServidorFacturacion");

            int conceptoactual;
            int nroconceptos;
            int enviosreales = 0;
            int abrioarchivo = 0;
            String ultimomedidordb = "";
            ErroresDeEnvio = 0;

            //nuevo procedimiento para guardar el archivo de resultados sin que se espere la guardada de foto y demas
            int EnviarXMaximo = 0;
            String ArchivoEnvio = VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA";
            MisEnviosHilos.archivo_EnvioGPS = ArchivoEnvio;

            if (MisEnviosHilos.abrir_EnvioGPS(MisEnviosHilos.archivo_EnvioGPS)) {
                MisEnviosHilos.Cerrar_EnvioGPS();
            }

            if (MisEnviosHilos.total_EnvioGPS >= Integer.parseInt(variables.maximoregaenviar.trim()) && Integer.parseInt(variables.maximoregaenviar.trim()) > 0) {
                EnviarXMaximo = 1;
                File CopiaGPRS = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/COPIAGPRS" + serialPDA + ".SDA");
                if (!CopiaGPRS.exists()) {
                    CrearArchivoEnvio(ArchivoEnvio);
                    MisEnviosHilos.archivo_EnvioGPS = VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA";
                }
                if (NroEnvios == 0) {
                    NroEnvios = Math.round(MisEnviosHilos.total_EnvioGPS / parseStringToInteger(variables.maximoregaenviar.trim()));
                }
            }

            //se comenta porq se pega el envio

            // Lectura directa de CO_COBRO.SDA en solo lectura (antes, de una copia completa por factura).
            // Registros de 113 bytes en posicion fija: los que ENVIOGPRS referencia ya estan escritos.
            InfoCobrosHilos.setArchivo_TablaCobrosRealizados(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CO_COBRO.SDA");
            File copiaHilosObsoleta = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CO_COBROHILOS.SDA");
            if (copiaHilosObsoleta.exists()) copiaHilosObsoleta.delete(); // ya no se usa; libera 5-17 MB

            File file_cobroHilosSerial = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/COBROSSALIDA" + serialPDA + ".SDA");//Ax: nuevo nombre

            if (!file_cobroHilosSerial.exists()) {
                try {
                    file_cobroHilosSerial.createNewFile();
                } catch (Exception e) {
                    Log.e("errorse", "error cobross " + e.getMessage());
                }
            }

            if (MisEnviosHilos.abrir_EnvioGPS(MisEnviosHilos.archivo_EnvioGPS)) {
                abrioarchivo = 1;
                if (MisEnviosHilos.total_EnvioGPS > 0) {
                    try {
                        if (InfoCobrosHilos.abrirSoloLectura_TablaCobrosRealizados(InfoCobrosHilos.getArchivo_TablaCobrosRealizados())) {
                            abrioarchivo = 2;
                            int TotalEnviados = 0;
                            RandomAccessFile rFile;

                            while (TotalEnviados < MisEnviosHilos.total_EnvioGPS) {
                                TotalEnviados++;
                                MisEnviosHilos.lectura_EnvioGPS(TotalEnviados);

                                if (!MisEnviosHilos.getEnvioGPS_IDCONTADOR().trim().equals("")) {
                                    enviosreales++;
                                    Log.e("INFO", "cuenta: " + MisEnviosHilos.getEnvioGPS_CUENTA().trim());

                                    if (!ultimomedidordb.equals(MisEnviosHilos.getEnvioGPS_CUENTA().trim())) { //llenar la coleccion de conceptos cobrados
                                        conceptoactual = parseStringToInteger(MisEnviosHilos.getEnvioGPS_PRIMERCONCEPTO());
                                        nroconceptos = parseStringToInteger(MisEnviosHilos.getEnvioGPS_NROCONCEPTOS().trim());
                                        variables.cuentamalajustada = 0;

                                        if (!variables.tipoDeRuta.equals("L")) { ///enerca
                                            //---------------- Ax: lee y saca de cobros a archivo 'desde' conceptoactual-->'hasta' nroconceptos
                                            int concact = conceptoactual;
                                            int nrocon = nroconceptos + concact;
                                            String strLine;
                                            int cont = 1;

                                            if (nroconceptos > 0) {
                                                rFile = new RandomAccessFile(file_cobroHilosSerial, "rw");
                                                for (int z = concact; z < nrocon; z++) {
                                                    Log.e("INFO", "Cobro Nro: " + z);
                                                    InfoCobrosHilos.lectura_TablaCobrosRealizados(z);
                                                    strLine = "";
                                                    strLine = InfoCobrosHilos.gettablaCobrosRealizados_NROCUENTACLIENTE() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_CONCEPTODECOBRO() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_INDICADORACTIVIDAD() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_VALOR() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_SALDOPENDIENTE() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_CUOTASPENDIENTES() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_IDCONCEPTO() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_IDCONVENIO() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_PRIMERCONVENIO() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_NROCONVENIOS() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_PORCENTAJE() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_RANGOMINIMO() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_RANGOMAXIMO() + ";" +
                                                            InfoCobrosHilos.gettablaCobrosRealizados_PERIODOFACTURADO() + ";" + "\r\n";
                                                    rFile.seek(rFile.length());
                                                    rFile.writeBytes(strLine);
                                                }
                                                rFile.close();
                                            }
                                        }
                                        ultimomedidordb = MisEnviosHilos.getEnvioGPS_CUENTA().trim();
                                    }
                                }
                                //fin de llenado de conceptos
                            }

                            if (enviosreales > 0) {//---------------------------------------------------------------------------------------------------- A
                                //nuevo proceso de enviar todos los datos del arreglo

                                if (TotalEnviados >= MisEnviosHilos.total_EnvioGPS) {
                                    MisEnviosHilos.Cerrar_EnvioGPS();
                                    InfoCobrosHilos.Cerrar_TablaCobrosRealizados();
                                    abrioarchivo = 0;
                                }

                                try {//----------------------------------------------------------------------------------------------------------------------------------------
                                    File nombreZipPorCrear;
                                    nombreZipPorCrear = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/" + "Tpl" + (Municipio + Seccion + Division) + ".zip");

                                    String ciclo0 = String.format("%1$4s", Ciclo).replace(" ", "0");
                                    ArrayList filestoZip = new ArrayList();

                                    filestoZip.add(new File(MisEnviosHilos.archivo_EnvioGPS));
                                    filestoZip.add(new File(file_cobroHilosSerial.getAbsolutePath()));

                                    String msgTemp = "";

                                    //Ax: rutaAGrabarTraer = Esta ruta se saca del archivo ArchivosCarga.cfi o ArchivosDesCarga.cfi  son iguales +  + @"CIC" + ciclo
                                    String msg = EnviarArchivo((rutaAdministrador + "CIC" + ciclo0), nombreZipPorCrear, filestoZip, trama, true);//to do: traer la trama desde inicio

                                    File f = new File(MisEnviosHilos.archivo_EnvioGPS);
                                    if (!msg.equals("ok")) { //Si falló
                                        File CopiaFile = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/COPIAGPRS" + serialPDA + ".SDA");
                                        if (CopiaFile.exists()) {
                                            File Original = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA");
                                            FileReader stream3 = new FileReader(VariablesGlobales.directorioactual + "/DATOSDESALIDA/COPIAGPRS" + serialPDA + ".SDA");
                                            BufferedReader reader = new BufferedReader(stream3);
                                            String linea = "";
                                            String dato;
                                            int cont = 0;
                                            RandomAccessFile writer = new RandomAccessFile(Original, "rw");//1117
                                            while ((linea = reader.readLine()) != null) {
                                                dato = linea + "\r\n";
                                                writer.seek(writer.length());
                                                writer.writeBytes(dato);
                                            }
                                            writer.close();
                                            reader.close();
                                            CopiaFile.delete();
                                        }
                                        NroEnvios = 0;

                                        if (!msgTemp.equals(msg)) {
                                            utils.Log(logfile, "[MenuDeLiquidacion]EnviarArchivo() msg :" + msg);
                                        }
                                        msgTemp = msg;
                                    } else { //Envio Exitoso!

                                        GuardarBackupEnvio();

                                        if (f.exists()) f.delete();
                                        File RenameOri = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/COPIAGPRS" + serialPDA + ".SDA");
                                        if (RenameOri.exists() && !f.exists()) {
                                            File Original = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA");
                                            RenameOri.renameTo(Original);
                                        }
                                    }

                                    if (nombreZipPorCrear.exists()) {
                                        nombreZipPorCrear.delete();
                                    }

                                    if (file_cobroHilosSerial != null && file_cobroHilosSerial.exists()) { //Ax: Según victor puedo borrar este archivo
                                        file_cobroHilosSerial.delete();
                                    }

                                    vecesRea++;
                                    if (vecesRea <= NroEnvios) {
                                        EnviarAlServidorFacturacion();
                                    }
                                } catch (Exception ex) {
                                    utils.Log(logfile, "[MenuDeLiquidacion]EnviarAlServidorFacturacion();" + "_" + infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "/" + ex.getMessage());
                                }
                            }//------------------------------------------------------------------------------------------------------------------- A
                        }
                    } catch (Exception ex) {
                        utils.Log(logfile, "[MenuDeLiquidacion]EnviarAlServidorFacturacion();" + infoClienteEntrada.gettablaEntradaClientes_Cuenta() + " / " + ex.getMessage());
                    }
                }//Fin ...hay registros para enviar al servidor
            } //Fin ...si pudo abrir el archivo y realizo el envio de registros

            //  }//esta activa la coleccion para enviar datos
            if (abrioarchivo == 2) {
                MisEnviosHilos.Cerrar_EnvioGPS();
                InfoCobrosHilos.Cerrar_TablaCobrosRealizados();
            } else if (abrioarchivo == 1) {
                MisEnviosHilos.Cerrar_EnvioGPS();
            }
            procesandoenvioenHilos = 0;
            vecesRea = 0;
            NroEnvios = 0;
            return;
        } catch (Exception ex) {
            Log.e("Tag", "EnviarAlServidorFacturacion|Error: " + ex.getMessage());
            utils.Log(logfile, "EnviarAlServidorFacturacion()| Error:" + ex.getMessage());
        }
    }

    /**
     * Comprime,y envia al servidor archivos y manda descomprimir, devuelve mensaje
     *
     * @param rutaAGrabarTraer  : se saca del archivo ArchivosCarga.cfi o ArchivosDesCarga.cfi  + @"CIC" + ciclo
     * @param nombreZipPorCrear : nombre del zip aun no creado para enviar
     * @param ArchivosAEnviar   : Array de la ruta full de los archivos por comprimir
     * @param trama             : usada en clase de envíos al sever
     * @param esEnvioCobro      : true define si son archivos de 'envios' o 'cobro', flase: los demas
     * @return
     */
    public String EnviarArchivo(String rutaAGrabarTraer, File nombreZipPorCrear, ArrayList ArchivosAEnviar, int trama, boolean esEnvioCobro) { //7800
        String respuestaWeb;

        //[!] Ax: comprimir los archivos -------------------------------------------------------------------------------
        respuestaWeb = utils.CreaZip(nombreZipPorCrear.getAbsolutePath(), ArchivosAEnviar);

        if (!respuestaWeb.contains("✓")) return (respuestaWeb);

        if (nombreZipPorCrear.length() <= 0) return "Error comprimiendo archivo";

        try {
            WSSoap wsoaps = new WSSoap(URL, paginaWs);
            String hash = utils.Md5Hash(nombreZipPorCrear.getAbsolutePath());

            try {
                //[!] Ax: verifica Si existe Directorio Archivo en server ------------------------------------------------
                respuestaWeb = wsoaps.VerificarSiexisteDirectorioArchivo("VerificarSiexiste_Directorio_Archivo", rutaAGrabarTraer, nombreZipPorCrear.getName());
                if (!respuestaWeb.equals("true"))
                    return "Sin Conexion o Sin directorio de trabajo:\n Ruta a traer| " + rutaAGrabarTraer + " " + respuestaWeb;
            } catch (Exception ex) {
                return "Sin Conexion o Sin directorio de trabajo.:\n Ruta a traer| " + rutaAGrabarTraer + " " + respuestaWeb;
            }
            //[!] Ax: envia archivo al server ----------------------------------------------------------------------------
            respuestaWeb = wsoaps.TerminalToServerReceive("Terminal_ToServerReceive", rutaAGrabarTraer, parseStringToInteger(esComprimido), nombreZipPorCrear.getAbsolutePath(), trama);

            if (!(respuestaWeb.equals("4") || respuestaWeb.equals("1")))
                return "Error Enviar Archivo Terminal_ToServerReceive: " + respuestaWeb;

            String serial = String.format("%1$15s", serialPDA).replace(" ", "0");//Serial de 15

            //[!] Ax: envia orden de descomprimir en el server
            metodo = "Descomprime";
            respuestaWeb = wsoaps.Descomprimir(metodo, rutaAGrabarTraer + "\\" + "DESCARGASENVIOGPRS", rutaAGrabarTraer + "\\" + nombreZipPorCrear.getName(), hash, serialPDA);

            if (!respuestaWeb.equals("true")) {
                return "Error Directorio Donde Descomprimir: " + respuestaWeb;
            }

            respuestaWeb = (rutaAGrabarTraer.substring(rutaAGrabarTraer.lastIndexOf("\\") + 1, rutaAGrabarTraer.length())) + ""; // Se convierte en :  @"CIC" + ciclo + \DescargasEnvioGPRS
            rutaAGrabarTraer = rutaAGrabarTraer.replace(respuestaWeb, "");//Ax: Se convierte en : c:\\enrutadorsimfa  (ojo lowercase)

            respuestaWeb = wsoaps.InsertarDatosTablasTemporales("InsertarDatosTemporales", rutaAGrabarTraer, respuestaWeb + "\\DESCARGASENVIOGPRS", serialPDA, "1");

            String cadena = rutaAGrabarTraer + "," + respuestaWeb + "\\DESCARGASENVIOGPRS" + "," + serialPDA + "," + "1";
            String resp = respuestaWS(respuestaWeb, cadena); //Se envia a evaluacion el mensaje del ws
            if (!resp.trim().equals("OK")) {
                return resp;
            }
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]EnviarArchivo().;" + ex.getMessage());
            return "Problemas EnviarArchivo()" + ex.getMessage();
        }
        banderaWsOcupado = false;
        return "ok";
    }

    private String respuestaWS(String response, String cadena) {
        try {
            if (!response.contains("|")) {
                utils.Log(logfile, "[MenuDeLiquidacion]respuestaWS().;" + response + " |cadena:" + cadena);
                return response;
            }
            //response = ENVIOGPRS:1,errores:0|COBROSSALIDA:0,errores:0|NOVEDADES:0,errores:0|AFOROS:0,errores:0|AUDITORIASUPERVISOR:0,errores:0|CERTIFICADOS:0,errores:0|CUENTASGPS:0,errores:0
            String mensaje = "";
            String[] rw = response.split("\\|");

            for (String st : rw) {
                String[] ss = st.split(",");
                String xx = ss[1].substring(ss[1].indexOf(":") + 1);
                if (!xx.equals("0")) {
                    mensaje += st + " - ";
                }
            }
            if (!mensaje.equals("")) {
                utils.Log(logfile, "[MenuDeLiquidacion]respuestaWS().;" + mensaje);
                return "[MenuDeLiquidacion]respuestaWS().;" + mensaje;
            }
            return "OK";
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]respuestaWS();" + "Error:" + ex.getMessage());
            return "[MenuDeLiquidacion]respuestaWS();" + "Error:" + ex.getMessage();
        }
    }

    //nuevo modelo de envio por arreglos directos a la base de datos. hacer un backup del archivo enviado
    private void GuardarBackupEnvio() {
        String nuevoEnvioGPRS = VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA";
        String backupEnvioGPRS = VariablesGlobales.directorioactual + "/DATOSDESALIDA/BKENVIOSGPRS.SDA";

        utils.CrearCopiaSin(nuevoEnvioGPRS, backupEnvioGPRS); //Crea una copis sin sobreescribir

        File file_backupEnvioGPRS_2 = new File(VariablesGlobales.directorioBackUp + "BKENVIOSGPRS.SDA");

        File file_backupEnvioGPRS = new File(backupEnvioGPRS);

        if (file_backupEnvioGPRS_2.exists()) {
            file_backupEnvioGPRS_2.delete();
        }

        utils.CrearCopia(file_backupEnvioGPRS.getAbsolutePath(), file_backupEnvioGPRS_2.getAbsolutePath());

        File fco_cobro_IPSM = new File(VariablesGlobales.directorioBackUp + "CO_COBRO.SDA");

        if (fco_cobro_IPSM.exists())
            fco_cobro_IPSM.delete();

        File fco_cobro = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CO_COBRO.SDA");
        utils.CrearCopia(fco_cobro.getAbsolutePath(), fco_cobro_IPSM.getAbsolutePath());

        File fNovedades_IPSM = new File(VariablesGlobales.directorioBackUp + "NOVEDADES.SDA");

        if (fNovedades_IPSM.exists())
            fNovedades_IPSM.delete();

        File fNovedades = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/NOVEDADES.SDA");

        if (fNovedades.exists())
            utils.CrearCopia(fNovedades.getAbsolutePath(), fNovedades_IPSM.getAbsolutePath());

        File fAforos_IPSM = new File(VariablesGlobales.directorioBackUp + "AFOROS.SDA");

        if (fAforos_IPSM.exists())
            fAforos_IPSM.delete();

        File fAforos = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/AFOROS.SDA");

        if (fAforos.exists())
            utils.CrearCopia(fAforos.getAbsolutePath(), fAforos_IPSM.getAbsolutePath());
    }

    private void procesoDeLiquidacionEImpresion(int procesoReimpresion) {
        int variarConsumo = 0;
        tomarFechaSistema("", "");
        infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
        infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
        infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);

        if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("N")) {
            tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(), infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
            infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
            infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);

            if (indicadorManual == 0)
                mensajeT("Alerta para Usuario" + "\nEl Cliente Actual\n" + "No se le Entrega Factura en Sitio\n", msgLargo);

            return;
        }

        if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals(" ")) {
            if (indicadorManual == 0)
                mensajeT("Alerta de Liquidacion \n" + "La cuenta Actual\n" + "No tiene Lectura para procesar\n" + infoClienteEntrada.gettablaEntradaClientes_Cuenta(), msgLargo);

            return;
        }

        imprimirFactura = true;
        facturaNoImpresaPorTecnico = false; // cada liquidacion empieza sin la respuesta "No imprimir"

        if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("L")) {
            if (Integer.parseInt(infoClienteEntrada.gettablaEntradaClientes_nrocobros().trim()) == 0) {
                if (indicadorManual == 0) {
                    mensajeT("Alerta en Liquidacion Cuenta\n" + "Cliente no se factura\n" + "por falta de conceptos de cobro\n", msgLargo);
                }
                escribirTablasSalida();
                return;
            }
            long resultado = validarEstadoCliente(variables.clienteactual, false, "L");

            if (resultado == 0) {
                infoClienteSalida.lectura_TablaClienteSalida(variables.clienteactual);

                if (MODO.equals("")) {
                }

                infoClienteSalida.lectura_TablaClienteSalida(variables.clienteactual);

                variarConsumo = 1;
                infoClienteSalida.settablaClienteSalida_fechavence(infoClienteEntrada.gettablaEntradaClientes_fechavence()); //[enerca] se añade
                infoClienteSalida.settablaClienteSalida_fechacorte(infoClienteEntrada.gettablaEntradaClientes_fechacorte()); //[enerca] se añade
                Log.e("error", "ind fact 5 " + "ejecutarLiquidacionCuenta()");

                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ejecutarLiquidacionCuenta ;" + getPhoneDate() + "-" + getPhoneHour();
                escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a ejecutarLiquidacionCuenta()");
                if (ejecutarLiquidacionCuenta() > 0) {
                    Log.e("error", "ind fact 5");
                    infoClienteSalida.settablaClienteSalida_INDFACTURACION("K");
                }
                Log.e("error", "verifica victor 2... " + VariablesGlobales.registroactual);
                infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
            }
            infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
        }

        if (VariablesGlobales.habilitadaimpresora == 0 && indicadorManual == 0) {
            mensajeT("Alerta de Impresora\n" + "La impresora se encuentra\n" + "Deshabilitada", msgLargo);
            return;//descomentar
        }

        if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("F")) {
            if (procesoReimpresion == 3) { //Ax: 3 es porque viene del menu desplegable (reimprimir_factura) y es para que no entre a éste Alert  Dialog de abajo

                tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(), infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
                infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
                infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);

                if (generarArchivoTextoImpresion() > 0) {
                    infoClienteSalida.lectura_TablaClienteSalida(variables.clienteactual);

                    // NUEVO PROCESO SI DESEA IMPRIMIRLA YA QUE ES UNA POSTAL PRO DEBE DE ESTAR LIQUIDADA ASI QUE HACER AQUI LA PREGUNTA
                    if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("P")) {
                        mensajeT("Esta es una cuenta Postal Se imprimira", msgMedio);
                        imprimirFactura = true;
                    }
                    if (imprimirFactura == true) {
                        if (procesoImpresionFactura(0) > 0) {
                            int numeroImpresiones = 0;
                            if (!infoClienteSalida.gettablaClienteSalida_NROIMPRESIONES().trim().equals("")) {
                                numeroImpresiones = parseStringToInteger(infoClienteSalida.gettablaClienteSalida_NROIMPRESIONES().trim());
                                infoClienteSalida.settablaClienteSalida_NROIMPRESIONES("0");
                            }

                            if (numeroImpresiones < 9) {
                                ++numeroImpresiones;
                                infoClienteSalida.settablaClienteSalida_NROIMPRESIONES("" + (numeroImpresiones));
                            }
                            tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(),
                                    infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
                            infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
                            infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
                        }
                    } else
                        mensajeT("No Se imprime factura por consumo excesivo: " + infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO(), msgLargo);

                    infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);

                    variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";procesoImpresionFactura ;" + getPhoneDate() + "-" + getPhoneHour();
                    escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin a procesoImpresionFactura()");

                    apuntadortarifaactiva = 0;
                    apuntadortarifareactiva = 0;
                    apuntadortarifaCT = 0;
                }
            } else {
                androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(this);
                builder.setTitle("Reimprimir la factura");
                builder.setView(cuerpoDialogoCliente(null, "Este cliente ya está facturado. ¿Imprime una copia de la factura?"));

                builder.setPositiveButton("Reimprimir factura", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(),
                                infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
                        infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
                        infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Inicia Gen. Arc Fac;"
                                + getPhoneDate() + " " + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion);
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";generarArchivoTextoImpresion ;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a generarArchivoTextoImpresion()");

                        if (generarArchivoTextoImpresion() > 0) {
                            infoClienteSalida.lectura_TablaClienteSalida(variables.clienteactual);
                            if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) > 5000
                                    && Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) > Double
                                    .parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim()) * 3)
                                imprimirFactura = false;
                            // else
                            // NUEVO PROCESO SI DESEA IMPRIMIRLA YA QUE ES UNA
                            // POSTAL PRO DEBE DE ESTAR LIQUIDADA ASI QUE HACER AQUI
                            // LA PREGUNTA
                            if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("P")) {
                                mensajeT("Esta es una cuenta Postal Se imprimira", msgMedio);
                                imprimirFactura = true;
                            }

                            if (imprimirFactura == true) {
                                if (procesoImpresionFactura(0) > 0) {
                                    infoClienteSalida.settablaClienteSalida_INDFACTURACION("F");
                                    int numeroImpresiones = 0;
                                    if (!infoClienteSalida.gettablaClienteSalida_NROIMPRESIONES().trim().equals(""))
                                        numeroImpresiones = parseStringToInteger(infoClienteSalida.gettablaClienteSalida_NROIMPRESIONES().trim());

                                    if (numeroImpresiones < 9) {
                                        ++numeroImpresiones;
                                        infoClienteSalida.settablaClienteSalida_NROIMPRESIONES("" + (numeroImpresiones));
                                    }
                                    tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(),
                                            infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
                                    infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
                                    infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
                                }
                            } else
                                mensajeT("No Se imprime factura por consumo excesivo: " + infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO(), msgLargo);

                            infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);

                            apuntadortarifaactiva = 0;
                            apuntadortarifareactiva = 0;
                            apuntadortarifaCT = 0;
                        }
                    }
                });

                builder.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                    }
                });
                builder.show();
            }
        } else if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("K")) {
            if (variables.impresionenlote > 0) {
                return;
            }

            //Ax: nuevo 'if' tomado de enerca
            String temp = infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim();
            double temp1 = 0;
            String MensajeAlerta = "";

            if (!temp.equals("")) {
                temp1 = parseStringToDouble(temp);
            }

            if ((temp1) - parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente()) > 30 && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente()) > 0 && infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("") && apuntadortarifareactiva == 0) {
                double consumoPromedio = parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente()) * 8;

                if (parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO()) > consumoPromedio) {
                    if (indicadorManual == 0) {
                        temp1 = 0;
                        temp = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim();
                        if (!temp.equals("")) {
                            temp1 = parseStringToDouble(temp);
                        }

                        double temp2 = 0;
                        temp = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim();
                        if (!temp.equals("")) {
                            temp2 = parseStringToDouble(temp);
                        }

                        if ((temp1) < (temp2))
                            MensajeAlerta = "Problemas con el Consumo Excesivo \n" + "Anomalia entregada " + medidorSalida.gettablaContadorSalida_ESTADOCRITICA() + "\n"
                                    + infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior() + "--" + infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA()
                                    + "\n para un consumo de:" + infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO();
                        else {
                            double resta = parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim()) - parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim());
                            MensajeAlerta = "Problemas con Lectura Inferior a la Actual \n" + "Anomalia Entregada " + medidorSalida.gettablaContadorSalida_ESTADOCRITICA() + "\n"
                                    + infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior() + "--" + infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA() + "=" +
                                    String.format("%1$-10s", resta)
                                    + "\n Liquidara promedio de:" + infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO();
                        }
                        //se comenta   fotoynovedad = true; //indica si foto y novedad se deben hacer en  procesarLectura3();
                    }
                    apuntadortarifaactiva = 0;
                    apuntadortarifareactiva = 0;

                    if (indicadorManual == 0 && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().equals("L")) {
                        MostrarAlertDialog("Imprimir la factura", "¿Imprime la factura de este cliente?", "procesoDeLiquidacionEImpresion20",
                                "No imprimir", "Imprimir factura", cuerpoDialogoCliente(motivoAlerta(MensajeAlerta), "¿Imprime la factura de este cliente?"));
                        ventanaConsumo = true;// Ax: indica que debo esperar respuesta para ir a procesarLecuras3
                        return;
                    }
                }
            }

            if (parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente()) == 0) {
                if (parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1()) > 0 ||
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2()) > 0 ||
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3()) > 0 ||
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4()) > 0 ||
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5()) > 0 ||
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo6()) > 0) {
                    if (infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim().equals(""))
                        infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("0");

                    if ((parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) - parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente())) > 500 && infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("")) {
                        if (indicadorManual == 0) {
                            MensajeAlerta = "Verificar Cliente por Promedios en cero\n" + "Evaluacion de Anomalia " + medidorSalida.gettablaContadorSalida_ESTADOCRITICA() + "\n"
                                    + infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior() + "--" + infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA()
                                    + "\n su Consumo es mayor a 30=> :" + infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO();

                            mensajeT(MensajeAlerta, msgLargo);

                            //secomenta fotoynoeda  fotoynovedad = true;
                        }
                        apuntadortarifaactiva = 0;
                        apuntadortarifareactiva = 0;

                        if (indicadorManual == 0 && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().equals("L")) {
                            MostrarAlertDialog("Imprimir la factura", "¿Imprime la factura de este cliente?", "procesoDeLiquidacionEImpresion20",
                                "No imprimir", "Imprimir factura", cuerpoDialogoCliente(motivoAlerta(MensajeAlerta), "¿Imprime la factura de este cliente?"));
                            ventanaConsumo = true;// Ax: indica que debo esperar respuesta para ir a procesarLecuras3
                            return;
                        }
                    }
                } else {
                    if (infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim().equals(""))
                        infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("0");

                    if (indicadorManual == 0) {
                        if ((parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) - parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente())) > 250 && infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("")) {
                            if (!infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().equals("L")) {
                                MensajeAlerta = "Verificar Factura por \ncliente con Historial \nde consumos en Cero\n" + medidorSalida.gettablaContadorSalida_ESTADOCRITICA() + "\n"
                                        + infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior() + "--" + infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA()
                                        + "\n Consumo mayor a 250=> :" + infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO();
                                mensajeT(MensajeAlerta, msgLargo);
                            }

                            //secomenta fotoynoeda fotoynovedad = true; // ejecutarProcesoDeFoto();    adicionarNovedad(1);
                        }
                    }
                }
            }

            tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(), infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
            infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
            infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);

            if (generarArchivoTextoImpresion() > 0) {
                if (indicadorManual == 0)
                    ProcesoEnviaAImpresion(imprimirFactura);
                infoClienteSalida.settablaClienteSalida_INDFACTURACION("F");
            }
            infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
        }
    }

    private void procesoDeLiquidacionEImpresion2() {
        tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(), infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
        infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
        infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
        //tal vez enerca doble medidor escribirTablasSalida();

        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";generarArchivoTextoImpresion ;" + getPhoneDate() + "-" + getPhoneHour();
        escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a procesoDeLiquidacionEImpresion2()");
        if (generarArchivoTextoImpresion() > 0) {
            ProcesoEnviaAImpresion(imprimirFactura);
        }
        procesarLectura3(); //El proceso procesoDeLiquidacionEImpresion originalmente era llamado por procesarLecturas2, como se interrumpio, pasa a procesarLecturas3
    }

    private void procesoDeLiquidacionEImpresion3() { //solo para reimpresion

        reimpresion_factura = false;
        tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(), infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
        infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
        infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);

        if (generarArchivoTextoImpresion() > 0) {
            ProcesoEnviaAImpresion(imprimirFactura);
            // Al reimprimir sale tambien la carta/acta si la cuenta la lleva (antes solo salia en la primera impresion).
            if (indicadorManual == 0 && debeEntregarCarta()) {
                yaimprimioRetiene = false;
                imprimirLabelRetencion();
            }
        }

        // IDENTIFICAR SI LA CUENTA ESTA EN UN ESTADO DE LECTURA // Y SE PUEDE IMPRIR Y PROCESAR PARA ENVIAR
        if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("L")) {
            guardarEnvioGPRS(1);// se mandaria a guardar en el archivo de envio
        }

        VariablesGlobales.registroactual = alterno;
        leerInformacionUsuario(1);
        visualizarInformacionCliente(0);
        cerrarArchivosFacturacion();
        limpiarMedidores();
    }

    //crear por aparte el proceso de imprimir realmente la factura

    private void ProcesoEnviaAImpresion(boolean Imprimir) {
        // if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) > 5000 && Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) > Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim()) * 3)
        if (imprimirFactura == Imprimir) {
            if (procesoImpresionFactura(0) == 1) {
                infoClienteSalida.settablaClienteSalida_INDFACTURACION("F");
                Integer NroImpresiones = 0;
                if (infoClienteSalida.gettablaClienteSalida_NROIMPRESIONES().trim().length() == 0) {
                    NroImpresiones = 0;
                    infoClienteSalida.settablaClienteSalida_NROIMPRESIONES("0");
                } else {
                    NroImpresiones = parseStringToInteger(infoClienteSalida.gettablaClienteSalida_NROIMPRESIONES().trim());
                }

                if (NroImpresiones < 9)//>!infoClienteSalida.gettablaClienteSalida_NROIMPRESIONES().trim().equals("9"))
                {
                    NroImpresiones++;
                    infoClienteSalida.settablaClienteSalida_NROIMPRESIONES(("" + NroImpresiones).trim());//"" + parseStringToInteger(infoClienteSalida.gettablaClienteSalida_NROIMPRESIONES()) + 1).trim());
                }
                tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(),
                        infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
                infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
                infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
            }
        } else {
            mensajeT("No Se imprime factura por consumo excesivo: " + parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()), msgLargo);
        }
        apuntadortarifaactiva = 0;
        apuntadortarifareactiva = 0;
        apuntadortarifaCT = 0;

        infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
    }

    /**
     * Envía a la impresora Bluetooth el label de retención cuando la factura
     * no se imprime por consumo excesivo o crítica 40.
     * Usa el mismo canal (btPrintService.write) que procedimientoDeImpresionPagina.
     */
    boolean yaimprimioRetiene = false;
    private void imprimirLabelRetencion() {
        try {
            if(yaimprimioRetiene) return;
            if (VariablesGlobales.habilitadaimpresora == 0 || indicadorManual == 1) return;
            if (VariablesGlobales.btPrintService == null) return;
            if (VariablesGlobales.btPrintService.getState() != btPrintFile.STATE_CONNECTED
                    && !VariablesGlobales.btPrintService.tieneImpresoraAsociada()) return; // la cola reconecta
            // Carta con plantilla segun la analitica (NOTIFICACION_DESVIACION / NOTIFICACION_VISITA, ;@SET carta.analitica).
            // Si ninguna plantilla aplica al codigo, sigue la carta desvia.pcx de siempre (caso 003 / DV3).
            if (plantillaCartaAnalitica() != null) {
                File carta = generarCartaConPlantilla();
                if (carta != null) yaimprimioRetiene = enviarArchivoCpcl(carta);
                return;
            }

            String nombre   = infoClienteEntrada.gettablaEntradaClientes_Nombre().trim();
            String direccion = infoClienteEntrada.gettablaEntradaClientes_Direccion().trim();
            String cuenta   = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
            String nrofactura  = infoClienteEntrada.gettablaEntradaClientes_Nrofactura() .trim();

            // Truncar para que no desborde el label
            if (nombre.length()   > 40) nombre   = nombre.substring(0, 40);
            if (direccion.length() > 40) direccion = direccion.substring(0, 40);

            //este proceso se debe quitar con el tiempo
            variables.amd = infoClienteEntrada.gettablaEntradaClientes_mes();//medidorSalida.gettablaContadorSalida_FECHALECTURA()
            Log.e("error", "colilla20 " + variables.amd);
            if (variables.amd.trim().length() == 0) {
                variables.amd = medidorSalida.gettablaContadorSalida_FECHALECTURA();
            }
            convertirFormatoDeFecha(variables.amd, variables.fechahoy, mesenformato, "AMD");

            String fecha = variables.mesenformato.replace(" ","");

            String label = "! 0 200 200 1150 1\r\n"+
                            "JOURNAL\r\n" +
                            "CONTRAST 0\r\n" +
                            "TONE 20\r\n" +
                            "SPEED 5\r\n" +
                            "POSTFEED 0\r\n" +
                            "PAGE-WIDTH 816\r\n" +
                            "BAR-NONE\r\n" +
                            "PCX 7 1 !<desvia.pcx\r\n" +
                            "T 5 1 590  10 " + cuenta + "\r\n" +
                            "T 7 0 635  55 " + nrofactura + "\r\n" +
                            "T 7 0 590  90 " + fecha + "\r\n" +
                            "T 7 0 140  165 " + nombre + "\r\n" +
                            "T 7 0 150  195 " + direccion + "\r\n" +
                            "PRINT\r\n";
            // Por la misma cola que la factura: sale despues de ella y sin intercalar bytes.
            yaimprimioRetiene = ColaImpresion.encolar(VariablesGlobales.btPrintService, label.getBytes(),
                    "retencion " + cuenta, (ok, detalle) -> {
                        if (!ok) utils.Log(logfile, "[MenuDeLiquidacion]imprimirLabelRetencion(): " + detalle);
                    });
        } catch (Exception e) {
            yaimprimioRetiene = false;
            utils.Log(logfile, "[MenuDeLiquidacion]imprimirLabelRetencion(): " + e.getMessage());
        }
    }

    // =====================================================================================
    // Impresion EBSA con plantilla CPCL (paquete com.gselectroCaqueta.impresion).
    // Reemplaza a generarArchivoTextoImpresion() + procedimientoUnionArchivos() cuando la
    // plantilla FORMATO_CORTA.CPCL esta instalada en DATOSDEENTRADA. Sin plantilla, la movil
    // sigue imprimiendo con el mecanismo anterior (Impresion.log + IMPRIMIR.TXT).
    // =====================================================================================

    /** El formato nuevo se activa por la sola presencia de la plantilla en DATOSDEENTRADA. */
    private boolean formatoEbsaActivo() {
        return new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/" + RenderFactura.PLANTILLA_CORTA).isFile();
    }

    /**
     * Codigo de la analitica de desviacion de la lectura actual (COMENTARIO2); DV3 sin codigo cuenta como 003.
     * Solo lee lo que dejo la analitica: no la cambia. Las cartas son de consumo alto, y el 001 tambien lo deja
     * "CONS. CERO DV1" (lecturas iguales): si la etiqueta de la analitica no es "CONS. ALTO ...", no hay carta.
     */
    private String codigoAnalitica() {
        String codigo = infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().trim();
        String etiqueta = infoClienteSalida.gettablaClienteSalida_IMPRESORA().trim();
        if (codigo.isEmpty() && etiqueta.equals("CONS. ALTO DV3")) codigo = "003";
        if (!etiqueta.startsWith("CONS. ALTO")) return "";
        return codigo;
    }

    /** La cuenta en pantalla lleva carta/acta por la analitica (la misma regla al liquidar y al reimprimir). */
    private boolean debeEntregarCarta() {
        return infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("003")
                || infoClienteSalida.gettablaClienteSalida_IMPRESORA().trim().equals("CONS. ALTO DV3")
                || plantillaCartaAnalitica() != null;
    }

    private String plantillaCartaAnalitica() {
        try {
            return new RenderFactura(new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA"),
                    new File(VariablesGlobales.directorioactual + "/LBLS")).plantillaCarta(codigoAnalitica());
        } catch (Throwable e) {
            utils.Log(logfile, "[MenuDeLiquidacion]plantillaCartaAnalitica(); " + e);
            return null;
        }
    }

    /**
     * Escribe LBLS/<cuenta>_<anio>_<mes>_DESV.LOG (o _VISITA) con la plantilla de carta que pide la analitica
     * y lo devuelve; null si no aplica ninguna o algo falla (la causa queda en LOGEVENTOS.LOG).
     */
    private File generarCartaConPlantilla() {
        String codigo = codigoAnalitica();
        try {
            AdaptadorMovil adaptador = new AdaptadorMovil(
                    infoClienteEntrada, infoClienteSalida, infoMedidorEntrada, infoRegistroEntrada,
                    infoRegistroSalida, infoCobrosLiquidados, descripcionConcepto, municipio, null);
            DatosFactura datos = adaptador.leer(descripcionTipoLectura(), "");
            datos.analitica = codigo; // el que disparo la entrega, aunque el adaptador relea el registro
            RenderFactura render = new RenderFactura(
                    new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA"),
                    new File(VariablesGlobales.directorioactual + "/LBLS"));
            RenderFactura.Salida salida = render.generarCarta(datos, AjustesImpresora.leer(
                    new File(VariablesGlobales.directorioactual + "/" + AjustesImpresora.ARCHIVO)));
            if (salida == null) return null;
            if (!salida.faltantes.isEmpty()) {
                utils.Log(logfile, "[MenuDeLiquidacion]generarCartaConPlantilla(); cuenta " + datos.cuenta
                        + " " + salida.plantilla + " claves sin dato: " + salida.faltantes);
            }
            escribeResumenTiempo("Carta " + salida.plantilla + " analitica " + codigo + "|" + VariablesGlobales.registroactual);
            return salida.archivo;
        } catch (Throwable e) {
            utils.Log(logfile, "[MenuDeLiquidacion]generarCartaConPlantilla(); analitica " + codigo + " " + e);
            return null;
        }
    }

    /**
     * Escribe LBLS/<cuenta>_<anio>_<mes>.LOG con el mismo nombre que hoy, asi
     * procedimientoDeImpresionPagina(), la reimpresion y el indice L<ciclo> no cambian.
     *
     * @return 1 si el archivo quedo escrito; 0 si no (la causa queda en LOGEVENTOS.LOG)
     */
    private int generarFacturaConPlantilla() {
        try {
            // MENSAJES.TXT (DatosSoporte): mensaje de interes por CDGOMNSJE ("15087A" = municipio DANE + A/T).
            // Si el archivo no esta, el adaptador sigue sin mensaje (la plantilla omite esas lineas).
            TablaMensajes mensajes = new TablaMensajes();
            if (!mensajes.abrir_TablaMensajes(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/MENSAJES.TXT")) {
                mensajes = null;
            }
            try {
                AdaptadorMovil adaptador = new AdaptadorMovil(
                        infoClienteEntrada, infoClienteSalida, infoMedidorEntrada, infoRegistroEntrada,
                        infoRegistroSalida, infoCobrosLiquidados, descripcionConcepto, municipio, mensajes);

                String version = VariablesGlobales.versionApp + " Lect.1" + infoClienteSalida.gettablaClienteSalida_LECTOR().trim()
                        + " Cont.ATI - " + (EsImpresora521 == 1 ? "ZQ-521" : "RW-420");

                DatosFactura datos = adaptador.leer(descripcionTipoLectura(), version);
                consumoImpreso = datos.totalConsumoActiva();
                cuentaConsumoImpreso = datos.cuenta;
                if (!datos.avisos.isEmpty()) {
                    utils.Log(logfile, "[MenuDeLiquidacion]generarFacturaConPlantilla(); cuenta " + datos.cuenta
                            + " avisos de lectura: " + datos.avisos);
                }
                if (datos.mensaje.isEmpty() && !datos.codigoMensaje.isEmpty()) {
                    utils.Log(logfile, "[MenuDeLiquidacion]generarFacturaConPlantilla(); cuenta " + datos.cuenta
                            + " sin mensaje de interes: codigo " + datos.codigoMensaje + " no esta en MENSAJES.TXT"
                            + (mensajes == null ? " (archivo no abierto)" : ""));
                }

                RenderFactura render = new RenderFactura(
                        new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA"),
                        new File(VariablesGlobales.directorioactual + "/LBLS"));
                // Intensidad, corrimiento X/Y y modelo que guarda ModuloConfigFormatoImpresion (ValoresFormato.log).
                AjustesImpresora ajustes = AjustesImpresora.leer(
                        new File(VariablesGlobales.directorioactual + "/" + AjustesImpresora.ARCHIVO));
                RenderFactura.Salida salida = render.generar(datos, ajustes);

                if (!salida.faltantes.isEmpty()) {
                    utils.Log(logfile, "[MenuDeLiquidacion]generarFacturaConPlantilla(); cuenta " + datos.cuenta
                            + " claves sin dato en " + salida.plantilla + ": " + salida.faltantes);
                }
                if (salida.degradada) {
                    utils.Log(logfile, "[MenuDeLiquidacion]generarFacturaConPlantilla(); cuenta " + datos.cuenta
                            + " con aseo impresa con FORMATO_CORTA porque FORMATO_LARGA.CPCL no esta instalada");
                }
                registrarEnIndiceLbl(salida.archivo.getName());
                barrasImpresas = MuestraFactura.barrasDelCpcl(salida.cpcl);
                cuentaBarrasImpresas = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
                escribeResumenTiempo("Factura con plantilla " + salida.plantilla + " " + ajustes + "|" + VariablesGlobales.registroactual);
                return 1;
            } finally {
                if (mensajes != null) mensajes.Cerrar_TablaMensajes();
            }
        } catch (Throwable e) {
            utils.Log(logfile, "[MenuDeLiquidacion]generarFacturaConPlantilla(); " + e);
            return 0;
        }
    }

    /**
     * Texto de "Tipo lectura" de la factura ("Toma Exitosa", "Inmueble Sin Servicio"...).
     * Misma resolucion que hace generarTextosMedidor() para causadesc, sin el prefijo " 0: ".
     */
    private String descripcionTipoLectura() {
        String causa = infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim();
        // 18 = consumo alto DV3 (lo pone la analitica): la factura oficial de EBSA lo imprime como "Toma Exitosa";
        // el aviso de visita va solo en la carta.
        if (causa.isEmpty() || causa.equals("0") || causa.equals("18")) return "Toma Exitosa";
        if (anomaliaDeLectura.abrir_AnomaliaDeNoLectura(anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura())) {
            anomaliaDeLectura.buscarbinario_AnomaliaDeNoLectura(causa);
            anomaliaDeLectura.Cerrar_AnomaliaDeNoLectura();
            if (anomaliaDeLectura.getEncontro_AnomaliaDeNoLectura() > 0) {
                return anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION().trim();
            }
        }
        return "Causal " + causa;
    }

    // Nombres ya presentes en el indice L<ciclo>...; se lee el archivo una vez por indice y sesion
    // en lugar de recorrerlo completo en cada factura (crece con la ruta).
    private final java.util.Set<String> nombresIndiceLbl = new java.util.HashSet<>();
    private String rutaIndiceLblCargado = null;
    private long tamanoIndiceLblCargado = -1;

    /** Mismo registro en LBLS/L<ciclo><mun><sec><div> que hace procedimientoUnionArchivos(). */
    private void registrarEnIndiceLbl(String nombreLog) throws IOException {
        // Cada impresión: si el LBL cambió (reimpresión) es otro elemento y el servidor lo reemplaza.
        encolarArchivoRest(ColaEnvio.LBL, new File(VariablesGlobales.directorioactual + "/LBLS/" + nombreLog));
        File indice = new File(VariablesGlobales.directorioactual + "/LBLS/" + "L" + Ciclo + Municipio + Seccion + Division);
        if (!indice.exists()) indice.createNewFile();
        String ruta = indice.getAbsolutePath();
        // Se recarga si cambia la ruta o si otro proceso modifico el archivo (el tamano no cuadra).
        if (!ruta.equals(rutaIndiceLblCargado) || indice.length() != tamanoIndiceLblCargado) {
            nombresIndiceLbl.clear();
            BufferedReader r = new BufferedReader(new FileReader(indice));
            try {
                String l;
                while ((l = r.readLine()) != null) {
                    if (l.length() >= 50) nombresIndiceLbl.add(l.substring(0, 50).trim());
                }
            } finally {
                r.close();
            }
            rutaIndiceLblCargado = ruta;
        }
        if (nombresIndiceLbl.contains(nombreLog)) {
            tamanoIndiceLblCargado = indice.length();
            return;
        }
        if (utils.EscribirLinea(indice, String.format("%1$-50s", nombreLog) + ";X\r\n")) {
            nombresIndiceLbl.add(nombreLog);
            tamanoIndiceLblCargado = indice.length();
        } else {
            rutaIndiceLblCargado = null; // se relee en la proxima factura y se reintenta
            utils.Log(logfile, "[MenuDeLiquidacion]registrarEnIndiceLbl(); no se pudo escribir " + nombreLog + " en " + ruta);
        }
    }

    private int procesoImpresionFactura(int dato) {
        infoClienteSalida.lectura_TablaClienteSalida(variables.clienteactual);

        double promedio = parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente());
        if (MODO.equals("")) {
            //nuevo proceso que retiene la facturacion si es criticado como 40
            if (TieneCausal40 != 0) {
                mensajeOk("Factura no se Imprime por Critica 18\n" +
                        "Cod. Cunta     : " + infoRegistroEntrada.gettablaRegistroDeEntrada_CUENTA() +
                        "\nLectura Ant  : " + infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior() +
                        "\nLect.Tomada  : " + infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA() +
                        "\nConsumo Calc.: " + (parseStringToDouble(infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA()) - parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior())) +
                        "\nLiqui.Factura: " + infoClienteSalida.gettablaClienteSalida_VALORFACTURADO() +
                        "\nVersion App  : " + VariablesGlobales.versionApp, "");
            }//retener factura cuando es rutal y el consumo es exagerado de la siguiente manera
            else {
                if (!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("F")) {
                    if (variables.EvaluarCritica40 == 0 || (variables.EvaluarCritica40 == 1 && (Double.parseDouble(PromedioCliente1) + Double.parseDouble(PromedioCliente2) + Double.parseDouble(PromedioCliente3)) == 0)
                            || (variables.EvaluarCritica40 == 1 && parseStringToDouble(infoClienteSalida.getTablaClienteSalida_CONSUMOFACTURADO().trim()) > (Double.parseDouble(PromedioCliente1) + Double.parseDouble(PromedioCliente2) + Double.parseDouble(PromedioCliente3)) * 5)) {
                        double ConsumoFacturadoAlto = Double.parseDouble(infoClienteSalida.getTablaClienteSalida_CONSUMOFACTURADO());//Convert.ToDouble(InfoClienteSalida.SCLIENTCONSUMO1)+
                        if (ConsumoFacturadoAlto > 2000 &&
                                ConsumoFacturadoAlto > (Double.parseDouble(PromedioCliente1) + Double.parseDouble(PromedioCliente2) + Double.parseDouble(PromedioCliente3)) * 5) {//&& !infoRegistroEntrada.gettablaRegistroDeEntrada_TIPOENERGIA().trim().equals("R")
                            mensajeOk("Factura  se Imprime\nCON CONSUMO EXCESIVO\n" +
                                    "Lectura Ant: " + infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior() + "\nLect.Tomada: " + infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA() + "\nConsumo Calc. " + (Double.parseDouble(infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA()) - Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior())) + "\nLiqui.Factura " + infoClienteSalida.gettablaClienteSalida_VALORFACTURADO(), "");
                        }
                    }
                }
            }
            if (formatoEbsaActivo()) {
                if (generarFacturaConPlantilla() == 0) {
                    mensajeT("No se pudo generar la factura\ncon la plantilla EBSA.\nRevise LOGEVENTOS.LOG", msgMedio);
                    return 0;
                }
            } else {
                procedimientoUnionArchivos();
            }
            reimprimirxerror = 0;
            if (indicadorManual == 0)
                if (VariablesGlobales.habilitadaimpresora == 0 && indicadorManual == 0) {
                    mensajeT("Alerta de Impresora\n" + "La impresora se encuentra\n" + "Deshabilitada", msgLargo);
                    return 0;//descomentar
                } else
                    procedimientoDeImpresionPagina(0);//descomentar
            return (0);
        } else {
            //if (indicadorManual == 0)
        }
        return (1);
    }

    /**
     * Encola un archivo CPCL tal cual esta en disco (byte a byte, con el FNC1 0x86 embebido) en
     * {@link ColaImpresion} y retorna sin esperar a la impresora: la pantalla queda libre para la
     * siguiente cuenta mientras sale el papel. Antes se enviaba en el hilo UI en bloques de 20
     * renglones con Thread.sleep(50) entre bloques.
     *
     * @return true si quedo en cola; false si la impresora no esta conectada o no se pudo leer.
     */
    private boolean enviarArchivoCpcl(File archivo) throws IOException {
        // Con el enlace caido pero la impresora ya asociada en la sesion, se encola igual: la cola
        // reconecta sola (hasta 4 s) antes de enviar.
        if (VariablesGlobales.btPrintService == null
                || (VariablesGlobales.btPrintService.getState() != btPrintFile.STATE_CONNECTED
                && !VariablesGlobales.btPrintService.tieneImpresoraAsociada())) {
            mensajeT("La impresora no esta conectada", msgLargo);
            return false;
        }
        byte[] datos = new byte[(int) archivo.length()];
        RandomAccessFile raf = new RandomAccessFile(archivo, "r");
        try {
            raf.readFully(datos);
        } finally {
            raf.close();
        }
        final String nombre = archivo.getName();
        return ColaImpresion.encolar(VariablesGlobales.btPrintService, datos, nombre, (ok, detalle) -> {
            escribeResumenTiempo("Impresion " + (ok ? "OK " : "FALLO ") + detalle);
            if (!ok) {
                utils.Log(logfile, "[MenuDeLiquidacion]enviarArchivoCpcl(); " + detalle);
                runOnUiThread(() -> preguntarReimpresion(archivo, detalle));
            }
        });
    }

    // Archivos con la pregunta de reimpresion abierta: si fallan varios seguidos no se apilan dialogos iguales.
    private final java.util.Set<String> reimpresionesPreguntadas = new java.util.HashSet<>();

    /**
     * La impresion fallo (la impresora no respondio o se corto el envio). No se reintenta sola: el tecnico
     * decide si la vuelve a mandar. "Reimprimir" reenvia el mismo .LOG (la cola reconecta antes de enviar).
     */
    private void preguntarReimpresion(final File archivo, String detalle) {
        if (isFinishing() || !reimpresionesPreguntadas.add(archivo.getAbsolutePath())) return;
        LinearLayout cuerpo = DialogosLectura.cuerpo(this);
        DialogosLectura.texto(cuerpo, "La impresora no respondió o se cortó el envío. ¿Vuelve a mandar la factura?");
        DialogosLectura.contexto(cuerpo, archivo.getName(), detalle);
        DialogosLectura.builder(this)
                .setTitle("No se pudo imprimir")
                .setView(DialogosLectura.desplazable(cuerpo))
                .setCancelable(false)
                .setPositiveButton("Reimprimir", (d, w) -> {
                    reimpresionesPreguntadas.remove(archivo.getAbsolutePath());
                    try {
                        escribeResumenTiempo("Reimpresion por decision del tecnico " + archivo.getName());
                        enviarArchivoCpcl(archivo);
                    } catch (IOException e) {
                        mensajeT("No se pudo leer " + archivo.getName(), msgLargo);
                    }
                })
                .setNegativeButton("Descartar", (d, w) -> {
                    reimpresionesPreguntadas.remove(archivo.getAbsolutePath());
                    escribeResumenTiempo("Reimpresion descartada por el tecnico " + archivo.getName());
                })
                .show();
    }

    private int procedimientoDeImpresionPagina(int dato) {
        String imprimira;
        String enviara2;
        String enviara3 = "";
        String codigobarras1 = "";
        String codigobarras2 = "";
        String codigobarras3 = "";
        String codigobarras4 = "";
        String fileName;
        int tamanno = 59;
        int limiteBarras = 60;//84
        int tamanoBloque = 20;//60

        File file = new File(VariablesGlobales.directorioactual + "/LBLS/" +
                infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_anio().trim() + "_" +
                infoClienteEntrada.gettablaEntradaClientes_mes().trim() + ".LOG");

        if (!file.exists()) {
            mensajeT("No existe el archivo de Impresion" + file.getAbsolutePath(), msgLargo);
            return 0;
        }

        try {
            tiempoInactivolaImpresora = 0;

            if (formatoEbsaActivo()) {
                // formato con plantilla: el archivo va completo y sin tocar
                if (!enviarArchivoCpcl(file)) return 0;
            } else
            if (dato == 0) {
                fileName = VariablesGlobales.directorioactual + "/LBLS/" +
                        infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_anio().trim() + "_" +
                        infoClienteEntrada.gettablaEntradaClientes_mes().trim() + ".LOG";

                FileReader leerImp = new FileReader(fileName);
                BufferedReader reader = new BufferedReader(leerImp);
                String linea;

                int contar = 1;
                imprimira = "";
                int contar2 = 0;

                while ((linea = reader.readLine()) != null) {
                    if (contar == limiteBarras) {
                        enviara2 = linea;
                        codigobarras1 = enviara2.substring(0, tamanno);
                        codigobarras2 = enviara2.substring(tamanno, enviara2.length()) + "\r\n";
                    } else if (contar == limiteBarras + 1 && tamanno == 59) {
                        enviara2 = linea;
                        codigobarras3 = enviara2.substring(0, tamanno);
                        codigobarras4 = enviara2.substring(tamanno, enviara2.length()) + "\r\n";
                    } else if (contar < limiteBarras)
                        imprimira += linea + "\r\n";
                    else
                        enviara3 += linea + "\r\n";

                    ++contar2;
                    if (contar2 >= tamanoBloque) {
                        enviar_al_puerto(imprimira, enviara3, codigobarras1, codigobarras2, codigobarras3, codigobarras4);
                        Thread.sleep(50);
                        contar2 = 0;
                        imprimira = "";
                        codigobarras1 = "";
                        codigobarras2 = "";
                        codigobarras3 = "";
                        codigobarras4 = "";
                        enviara3 = "";
                    }
                    ++contar;
                }

                reader.close();

                if (imprimira.length() > 0 || enviara3.length() > 0 || codigobarras1.length() > 0 || codigobarras3.length() > 0) {
                    enviar_al_puerto(imprimira, enviara3, codigobarras1, codigobarras2, codigobarras3, codigobarras4);
                    Thread.sleep(50);
                    imprimira = "";
                    codigobarras1 = "";
                    codigobarras2 = "";
                    codigobarras3 = "";
                    codigobarras4 = "";
                    enviara3 = "";
                }
            } else {
                fileName = VariablesGlobales.directorioactual + "/LBLS/" +
                        infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_anio().trim() + "_" +
                        infoClienteEntrada.gettablaEntradaClientes_mes().trim() + ".LOG";
                RandomAccessFile reader = new RandomAccessFile(fileName, "rw");

                int contar = 0;
                imprimira = "";
                codigobarras1 = "";
                codigobarras2 = "";
                codigobarras3 = "";
                codigobarras4 = "";
                enviara3 = " ";
                reader.seek(0);

                for (int i = 1; i < reader.length(); i++) {
                    imprimira += reader.readLine() + "\r\n";
                    ++contar;
                    if (contar >= 60) {
                        enviar_al_puerto(imprimira, enviara3, codigobarras1, codigobarras2, codigobarras3, codigobarras4);
                        Thread.sleep(50);
                        contar = 0;
                        imprimira = "";
                        codigobarras1 = "";
                        codigobarras2 = "";
                        codigobarras3 = "";
                        codigobarras4 = "";
                        enviara3 = "";
                    }
                    i = i + reader.readLine().length();
                }

                reader.close();

                if (imprimira.length() > 0 || enviara3.length() > 0 || codigobarras1.length() > 0) {
                    Log.e("error", "puerto 3");
                    enviar_al_puerto(imprimira, enviara3, codigobarras1, codigobarras2, codigobarras3, codigobarras4);
                    Thread.sleep(50);
                    codigobarras1 = "";
                    codigobarras2 = "";
                    codigobarras3 = "";
                    codigobarras4 = "";
                    enviara3 = " ";
                }
            }
            Calendar calendar2 = Calendar.getInstance();

            tiempoInactivolaImpresora = (calendar2.get(Calendar.HOUR_OF_DAY) * 3600) + (calendar2.get(Calendar.MINUTE) * 60)
                    + (calendar2.get(Calendar.SECOND));
        } catch (Exception e) {
            utils.Log(logfile, "procedimientoDeImpresionPagina " + e.getMessage());
            mensajeT("Error en envio de Impresion de la Factura", msgLargo);
        }
        return 1;
    }

    private void enviar_al_puerto(String imprime, String imprime2, String barras1, String barras2, String barras3, String barras4) {
        int i;
        try {
            byte[] outputData;
            byte[] outputData2 = new byte[1];
            outputData2[0] = (byte) 134;

            int tamano = imprime.length();
            if (tamano > 0) {
                outputData = imprime.getBytes();
                VariablesGlobales.btPrintService.write(outputData);
            }
            if (barras1.length() > 0) {
                outputData = barras1.getBytes();
                VariablesGlobales.btPrintService.write(outputData);
                // TODO VariablesGlobales.btPrintService.write(outputData2, 0,
                // 1);
                VariablesGlobales.btPrintService.write(outputData2);
                outputData = barras2.getBytes();
                VariablesGlobales.btPrintService.write(outputData);
            }
            if (barras3.length() > 0) {
                outputData = barras3.getBytes();
                VariablesGlobales.btPrintService.write(outputData);
                // TODO VariablesGlobales.btPrintService.write(outputData2, 0,
                // 1);
                VariablesGlobales.btPrintService.write(outputData2);
                outputData = barras4.getBytes();
                VariablesGlobales.btPrintService.write(outputData);
            }

            // envio cadena dos del sitema donde esta el cupon
            byte[] outputData3;

            tamano = imprime2.length();

            if (tamano > 0) {
                outputData3 = imprime2.getBytes();
                VariablesGlobales.btPrintService.write(outputData3);
            }
        } catch (Exception ex) {
            mensajeT("Problemas enviando a la impresora " + ex.toString(), msgLargo);
        }
    }

    private void procedimientoUnionArchivos() {//17639023
        int mesesatraso = 1;
        if (Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()) > 1)
            mesesatraso = 2;

        // proceso si fue facturado deberia impresar el proceso de creacion de
        // archivos donde creo que cuando manda a procesar la impresion
        String nombreArchivoImp = VariablesGlobales.directorioactual + "/Impresion.log";
        String nombreArchivoProcesado = VariablesGlobales.directorioactual + "/DatosDeEntrada/imprimir.txt";

        String valortextoImp;
        String valortextoLog;

        File archivoImp = new File(nombreArchivoImp);
        File archivoProcesado = new File(nombreArchivoProcesado);

        if (archivoImp.exists() && archivoProcesado.exists()) {
            String archivoLog = VariablesGlobales.directorioactual + "/LBLS/" +
                    infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_anio().trim() + "_" +
                    infoClienteEntrada.gettablaEntradaClientes_mes().trim() + ".LOG";
            // Log.e("errora", " archivlo name " + infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_anio().trim() + "_" +
            //   infoClienteEntrada.gettablaEntradaClientes_mes().trim() + ".LOG");

            if (indicadorManual == 1) // nuevo para cuando se le da automatico si esta en 1
                archivoLog = VariablesGlobales.directorioactual + "/LBLS/" +
                        infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_anio().trim() + "_" +
                        infoClienteEntrada.gettablaEntradaClientes_mes().trim() + ".LOG";

            File fileArchivoLog = new File(archivoLog);

            if (fileArchivoLog.exists())
                fileArchivoLog.delete();

            try {
                RandomAccessFile escribirLog = new RandomAccessFile(fileArchivoLog, "rw");
                RandomAccessFile leerLog = new RandomAccessFile(archivoProcesado, "rw");

                valortextoLog = leerLog.readLine();
                int contar = 1;

                String linea = "";

                try {
                    FileReader leerImp = new FileReader(archivoImp);
                    BufferedReader br = new BufferedReader(leerImp);

                    while ((linea = br.readLine()) != null) {
                        valortextoImp = linea;
                        valortextoLog = "";

                        if ((contar > 9 && contar <= 80)) {//79
                            valortextoLog = leerLog.readLine();
                        }

                        if (contar < 84) {
                            if (contar == 81 || contar == 82 || contar < 10) {
                                Log.e("INFO", "Print: " + valortextoImp + "\r\n");
                                escribirLog.writeBytes(valortextoImp + "\r\n");
                            } else {
                                Log.e("INFO", "Print: " + valortextoImp + " " + valortextoLog + "\r\n");
                                escribirLog.writeBytes(valortextoImp + " " + valortextoLog + "\r\n");
                            }
                        }

                        contar++;
                    }
                    leerImp.close();

                    // Escritura del archivo L para el Envio de los LBLS
                    File impresiones = new File(VariablesGlobales.directorioactual + "/LBLS/" + "L" + Ciclo + Municipio + Seccion + Division);
                    if (!impresiones.exists()) {
                        impresiones.createNewFile();
                    }
                    FileReader stream3 = new FileReader(VariablesGlobales.directorioactual + "/LBLS/" + "L" + Ciclo + Municipio + Seccion + Division);
                    BufferedReader reader = new BufferedReader(stream3);
                    String linealbl = "";
                    String dato;
                    int cont = 0;
                    String linecompare = "", linetowirte = "";

                    while ((linealbl = reader.readLine()) != null) {
                        dato = linealbl;
                        linecompare = dato.substring(0, 50).trim();
                        linetowirte = archivoLog.substring(archivoLog.lastIndexOf("/") + 1, archivoLog.length());
                        if (linecompare.equals(linetowirte)) {
                            cont++;
                        }
                    }
                    reader.close();
                    if (cont == 0) {
                        utils.EscribirLinea(impresiones, String.format("%1$-50s", archivoLog.substring(archivoLog.lastIndexOf("/") + 1, archivoLog.length())) + ";X\r\n");
                    }
                    encolarArchivoRest(ColaEnvio.LBL, new File(archivoLog));
                } catch (Exception e) {
                    utils.Log(logfile, "[MenuDeLiquidacion]procedimientoUnionArchivos(); " + e.getMessage());
                    System.out.println("Excepcion leyendo fichero " + archivoImp + ": " + e);
                }

                leerLog.close();
                escribirLog.close();
            } catch (FileNotFoundException e) {
                utils.Log(logfile, "[MenuDeLiquidacion]procedimientoUnionArchivos(); " + e.getMessage());

                e.printStackTrace();
            } catch (IOException e) {
                utils.Log(logfile, "[MenuDeLiquidacion]procedimientoUnionArchivos(); " + e.getMessage());
                e.printStackTrace();
            }
        } else
            mensajeT("Archivo no existe: " + archivoImp + "\n o " + archivoProcesado, msgLargo);
    }

    // Texto del formato anterior (IMPRIMIR.TXT) armado en memoria mientras corre
    // generarArchivoTextoImpresion(); null fuera de ese metodo (entonces se escribe directo como antes).
    private StringBuilder bufferImpresion = null;

    /**
     * Arma el texto del formato anterior en memoria y lo escribe UNA vez al final, y solo si se va a usar
     * (sin plantilla EBSA). Antes cada renglon abria/cerraba IMPRIMIR.TXT (~90 veces por factura) aunque
     * con plantilla el archivo nunca se leia. Los generarTextos* se siguen ejecutando: tienen efectos
     * sobre el estado de la liquidacion y generarTextosMedidor() puede cancelar la impresion.
     */
    protected int generarArchivoTextoImpresion() {
        leerInformacionUsuario(3);
        if (indicadorManual == 1) {
            return 1;
        }
        bufferImpresion = new StringBuilder(8192);
        try {
            return generarArchivoTextoImpresionEnBuffer();
        } finally {
            String texto = bufferImpresion.toString();
            bufferImpresion = null;
            if (!formatoEbsaActivo()) volcarArchivoImpresion(texto);
        }
    }

    private void volcarArchivoImpresion(String texto) {
        File archivo = new File(VariablesGlobales.directorioactual + "/DatosDeEntrada/imprimir.txt");
        try {
            if (archivo.exists()) archivo.delete();
            RandomAccessFile w = new RandomAccessFile(archivo, "rw");
            try {
                w.writeBytes(texto);
            } finally {
                w.close();
            }
        } catch (IOException e) {
            utils.Log(logfile, "[MenuDeLiquidacion]volcarArchivoImpresion(); " + e.getMessage());
        }
    }

    private int generarArchivoTextoImpresionEnBuffer() {
        String comando;
        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";generarArchivoTextoImpresion ;" + getPhoneDate() + "-" + getPhoneHour();
        escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a generarArchivoTextoImpresion()");

        if (infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior().trim().equals("") || infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior().length() < 10) {
            Calendar cal = new GregorianCalendar();
            cal.add(cal.MONTH, -1);
            Date date = cal.getTime();
            SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy");
            String formatteDate = df.format(date);
            infoMedidorEntrada.settablaMedidorEntrada_Fechalectanterior(formatteDate);
        }

        convertirFormatoDeFecha(infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior(), fechaanteriorenformato, mesenformato, "D/M/A");

        comando = "Creacion impresion\r\n";

        generarArchivoCabecera(comando);
        generarTextoInformacionBasica();

        if (variables.evaluarConServicio(infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim()) == 1) {
            if (!generarTextosMedidor())
                return 0;

            //    if (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()) != 3)//== 1
            generarTextosHistoricoConsumos();
            //    else
        } else {
            int espacios2 = (int) 7 - (infoClienteSalida.gettablaClienteSalida_VALORFACTURADO().trim().length() / 2);
            String sp2 = "";
            String formatopesos22 = String.format("%1$" + espacios2 + "s", sp2) + "$ " + formateo(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_VALORFACTURADO().trim()));
            comando = formatopesos22;
            escribaTextoDeImpresion(comando);
            escribirLineaEnBlanco(16);
        }

        generarTextosSubsidioContribuciones();

        generarTextosConceptos(0);
//arreglar ebsa infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior()
        convertirFormatoDeFecha("26/08/2026", fechaanteriorenformato, mesenformato, "D/M/A");
        fechaanteriorenformato = variables.fechahoy;

        convertirFormatoDeFecha(variables.amd, fechaanteriorenformato, mesenformato, "AMD");
        generarTextosColillaFactura();
        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";generarArchivoTextoImpresion ;" + getPhoneDate() + "-" + getPhoneHour();
        escribeResumenTiempo(variableResumenLiquidacion + " " + " FIM a generarArchivoTextoImpresion()");

        return 1;
    }

    void generarTextosVarios() {
        String comando = String.format("%-18s", infoClienteEntrada.gettablaEntradaClientes_Ruta().trim()).replace(' ', ' ') + infoClienteEntrada.gettablaEntradaClientes_Estrato().trim() + "\r\n" +
                infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        escribaTextoDeImpresion(comando);

        String cadenanivel;
        switch (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Niveldetension())) {
            case 1:
                cadenanivel = "1 Secundaria    ";
                break;
            case 2:
                cadenanivel = "2 Primaria      ";
                break;
            case 3:
                cadenanivel = "3 Subtransmision";
                break;
            default:
            case 4:
                cadenanivel = "4 Transmision   ";
                break;
        }
        comando = cadenanivel.substring(0, 15) + "   " + infoClienteEntrada.gettablaEntradaClientes_cargainstalada().trim();
        escribaTextoDeImpresion(comando);
        comando = String.format("%1$-10s", parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim())) + " " + infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().substring(0, 8) + "    " +
                infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().substring(0, 5) + "   "; //.PadRight(10, ' ')...
        if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R"))
            comando += String.format("%1$-6s", (int) (parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO()) - parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2())));//PadRight(6, ' ')
        else
            comando += String.format("%1$-6s", (int) (variables.ejecutarAjusteUnidades(parseStringToDouble(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()))));

        escribaTextoDeImpresion(comando);

        comando = String.valueOf(infoClienteEntrada.gettablaEntradaClientes_nombrecircuito()).substring(0, 16);// infoClienteEntrada.E_CLIENT_NODO_CIRCUITO;
        escribaTextoDeImpresion(comando);
        comando =  infoRegistroEntrada.gettablaRegistroDeEntrada_ano1() + infoRegistroEntrada.gettablaRegistroDeEntrada_periodo1() + "\r\n" +
                     infoRegistroEntrada.gettablaRegistroDeEntrada_ano2() + infoRegistroEntrada.gettablaRegistroDeEntrada_periodo2() + "\r\n" +
                     infoRegistroEntrada.gettablaRegistroDeEntrada_ano3() + infoRegistroEntrada.gettablaRegistroDeEntrada_periodo3() + "\r\n" +
                     infoRegistroEntrada.gettablaRegistroDeEntrada_ano4() + infoRegistroEntrada.gettablaRegistroDeEntrada_periodo4() + "\r\n" +
                     infoRegistroEntrada.gettablaRegistroDeEntrada_ano5() + infoRegistroEntrada.gettablaRegistroDeEntrada_periodo5() + "\r\n" +
                     infoRegistroEntrada.gettablaRegistroDeEntrada_ano6() + infoRegistroEntrada.gettablaRegistroDeEntrada_periodo6(); //PadLeft(2, '0')....
        escribaTextoDeImpresion(comando);
        comando = "\r\n" + "\r\n" + "\r\n" + "\r\n" + "\r\n" + "";
        escribaTextoDeImpresion(comando);

        comando = infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1() + "\r\n" +
                infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2() + "\r\n" +
                infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3() + "\r\n" +
                infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4() + "\r\n" +
                infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5() + "\r\n" +
                infoRegistroEntrada.gettablaRegistroDeEntrada_consumo6() + "\r\n";
        if (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral()) != 3)
            comando += variables.ejecutarAjusteUnidades(parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())) + "";
        else
            comando += variables.ejecutarAjusteUnidades(parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())) + "";

        escribaTextoDeImpresion(comando);
    }

    int generarTextosConceptos(int segundapagina) {
        int cantidadconceptos;
        int punteroconceptos;
        int totalconceptosvalidos = 0;
        int totalconceptosvalidosAseo = 0;
        String fpesos;
        double valor;
        double valormasconceptos = 0;
        String comando;
        comandoconceptosAseo ="";
        String fpesos1 = " ";
        double valorfinanciacion;
        sumarbloqueenergia = 0;
        double acumuladootros = 0;
        double acumuladootrosAseo = 0;

        double sumaAlumbrado = 0;
        comandoconceptos = "";
        comandocartera = "";
        comandofinanciacion = "";
        TotalAseo = 0;
        escribeResumenTiempo(  "Inicia proceso de Impresion de conceptos|" + VariablesGlobales.registroactual);
        variables.formatofinanciero = " ";
        punteroconceptos = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_primercobro());
        cantidadconceptos = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_nrocobros());
        variables.valorfacturadoenergia = "";
        variables.tienedeuda = 0;

        variables.valorconsumo = 0.00;
        valorconsumo = 0;
        int contarconceptos = 0;

        variables.valorconsumo = 0;
        aseo = "";
        periodofacturado = "";
        costoservicio = "";
        subsidiocontribucion = "";
        MensajeFoes = "";
        TieneConcepto51 = 0;
        alumbrado = "         0";
        SubsidioAseo = "0";
//se debe de implementar lo de aseo igual que en calarca
        infoCobrosLiquidados.abrir_TablaCobrosRealizados(infoCobrosLiquidados.getArchivo_TablaCobrosRealizados()); //ax new
        while (cantidadconceptos > 0) {
            --cantidadconceptos;

            ++contarconceptos;
            descripcionConcepto.encontro_TablaDescripcionConceptos = 0;
            infoCobrosLiquidados.lectura_TablaCobrosRealizados(punteroconceptos++);
            valor = parseStringToDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim().equals("") ? "0" : infoCobrosLiquidados.gettablaCobrosRealizados_VALOR());

            if (infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim().length() == 0)
                infoCobrosLiquidados.settablaCobrosRealizados_Valor("         0");
            valor = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().replace("-", "0"));
            if (Integer.parseInt(infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim()) == 0)
                variables.tienedeuda = 1;

            if (infoCobrosLiquidados.gettablaCobrosRealizados_IDCONCEPTO().trim().equals("")) {
                if (descripcionConcepto.abrir_TablaDescripcionConceptos(descripcionConcepto.getArchivo_TablaDescripcionConceptos())) {
                    descripcionConcepto.lectura_TablaDescripcionConceptos(1);
                    descripcionConcepto.Cerrar_TablaDescripcionConceptos();
                }
            } else if (parseStringToInteger(infoCobrosLiquidados.gettablaCobrosRealizados_IDCONCEPTO()) > 0) {
                if (descripcionConcepto.abrir_TablaDescripcionConceptos(descripcionConcepto.getArchivo_TablaDescripcionConceptos())) {
                    descripcionConcepto.lectura_TablaDescripcionConceptos(parseStringToInteger(infoCobrosLiquidados.gettablaCobrosRealizados_IDCONCEPTO()));
                    descripcionConcepto.Cerrar_TablaDescripcionConceptos();
                }
            }
            if (descripcionConcepto.encontro_TablaDescripcionConceptos == 0) {
                descripcionConcepto.settablaDescripcionConceptos_DESCRIPCION("COBRO RELIQUIDADO"); // Esto es porque no esta encontrando la desc concepto
            }

            if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("X")) {
                //METODO DE ESCRIBIR LA FINANCIACION AL ARCHIVO
                variables.formatofinanciero = "$ " + String.format("%1$8s", parseStringToInteger(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim())) + "  $ " + String.format("%1$8s", infoCobrosLiquidados.gettablaCobrosRealizados_RANGOMINIMO().trim()) + "  "
                        + " $  " + infoCobrosLiquidados.gettablaCobrosRealizados_SALDOPENDIENTE() + "    $  " + infoCobrosLiquidados.gettablaCobrosRealizados_CUOTASPENDIENTES() + "    $ " + infoCobrosLiquidados.gettablaCobrosRealizados_RANGOMAXIMO();

                comandocartera = variables.formatofinanciero;

                valorfinanciacion = valor;

                fpesos = "$" + String.format("%1$14s", formateo(valorfinanciacion));
                fpesos1 = "$" + String.format("%1$14s", formateo(valorfinanciacion));
            }

            if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("F")) {
                //METODO DE ESCRIBIR LA FINANCIACION AL ARCHIVO
                //   if (cantidadconceptos + 1 == Convert.ToInt32(InfoClienteEntrada.ECLIENTNRODECONCEPTOS) || cantidadconceptos + 1 == Convert.ToInt32(InfoClienteEntrada.ECLIENTNRODECONCEPTOS) - 1)
                if (infoCobrosLiquidados.gettablaCobrosRealizados_SALDOPENDIENTE().trim().equals(""))
                    infoCobrosLiquidados.settablaCobrosRealizados_saldopendiente("0");

                if (infoCobrosLiquidados.gettablaCobrosRealizados_CUOTASPENDIENTES().trim().equals(""))
                    infoCobrosLiquidados.settablaCobrosRealizados_cuotaspendientes("0");

                if (infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim().equals(""))
                    infoCobrosLiquidados.settablaCobrosRealizados_Valor("0");

                variables.formatofinanciero = "  $  " + infoCobrosLiquidados.gettablaCobrosRealizados_RANGOMINIMO().trim() + "    " + infoCobrosLiquidados.gettablaCobrosRealizados_PORCENTAJE()
                        + "     $  " + infoCobrosLiquidados.gettablaCobrosRealizados_VALOR() + "   " + infoCobrosLiquidados.gettablaCobrosRealizados_CUOTASPENDIENTES() + "          $ "
                        + (parseStringToInteger(infoCobrosLiquidados.gettablaCobrosRealizados_SALDOPENDIENTE().trim().replace(",", ".")));
                comandofinanciacion = variables.formatofinanciero;

                if (parseStringToDouble(infoCobrosLiquidados.gettablaCobrosRealizados_SALDOPENDIENTE()) > 0)
                    valorfinanciacion = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_SALDOPENDIENTE().trim()) - Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
                else
                    valorfinanciacion = valor;

                fpesos = "$" + String.format("%1$14s", formateo(valorfinanciacion));
                fpesos1 = "$" + String.format("%1$14s", formateo(valor));
            }

            fpesos = "$" + String.format("%1$12s", formateo(valor));

            //se cambia la condicion porque ya llega dos veces
            //aqui seria comparar con los conceptos que estan en los camvenios
            //se quita el hecho de ejecutar la impresion por aparte del alumbrado publico
                    if (Integer.parseInt(descripcionConcepto.gettablaDescripcionConceptos_CODIGO().trim()) == 21 || Integer.parseInt(descripcionConcepto.gettablaDescripcionConceptos_CODIGO().trim()) == 31) {
                        variables.valorfacturadoenergia = fpesos;
                    }
                    if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("D")) {
                        sumarbloqueenergia = sumarbloqueenergia - valor;
                    }
                    else {
                        if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("C"))
                            sumarbloqueenergia += valor;
                    }

                    if (Integer.parseInt(infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim()) == 607 || (Integer.parseInt(infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim()) == 608)) {
                        if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("D"))
                            comando = "Ajuste al Peso              <" + fpesos + ">";//+"\r\n";
                        else
                            comando = "Ajuste al Peso               " + fpesos;//+"\r\n";
                    } else if (Integer.parseInt(infoCobrosLiquidados.gettablaCobrosRealizados_IDCONCEPTO().trim()) > 0) {
                        if ((Integer.parseInt(infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim()) == 110) && (valor == 0))
                            comando = "";//+"\r\n";
                        else {
                            if ((infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("D")))//SE ELIMINA YA QUE NO SE HACE NADA CON EL || (infoCobrosLiquidados.SCOBROINDICADORACTIVIDAD[0] == 'F'))
                            {
                                comando = descripcionConcepto.gettablaDescripcionConceptos_DESCRIPCION().substring(0,25) + "     <" + fpesos + ">";//+"\r\n";
                            } else {
                                if (valor >= 0) {
                                        comando = descripcionConcepto.gettablaDescripcionConceptos_DESCRIPCION().substring(0,25) + "      " + fpesos;//+"\r\n" ;
                                } else {
                                        comando = descripcionConcepto.gettablaDescripcionConceptos_DESCRIPCION().substring(0,25) + "     <" + fpesos + ">";//+"\r\n";
                                }
                            }
                        }
                    } else {
                        if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("D") || (valor < 0))
                            comando = "CREDITO SIN DESCRIP.     <" + fpesos + ">";//+"\r\n";
                        else
                            comando = "CREDITO SIN DESCRIP.     " + fpesos;//+"\r\n";
                    }

                    //nuevo para sumar los registros de aseo
                    if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("A") ||
                          infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("Y")){
                        if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("A") ) {
                            TotalAseo = TotalAseo + Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().replace("-", "0"));
                        }else
                        {
                            TotalAseo = TotalAseo - Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR());
                        }
                    }

                    if (!infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("F")
                       && !infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("X")
                       && !infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("A")
                       && !infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("Y")) {
                            if (totalconceptosvalidos < 6) {//6 eran con arreglo eran 8
                                if (valor == 0 ) {
                                    //no se imprimr el concepto en cero
                                } else {
                                    comandoconceptos += comando + "\r\n";
                                    totalconceptosvalidos++;
                                }
                            } else {
                                acumuladootros = acumuladootros + valor;
                            }
                    }
                    else
                    {
                        if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("A")
                            || infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().trim().equals("Y")) {
                            if (totalconceptosvalidosAseo < 6) {//6 eran con arreglo eran 8
                                if (valor == 0 ) {
                                    //no se imprimr el concepto en cero
                                } else {
                                    comandoconceptosAseo += comando + "\r\n";
                                    totalconceptosvalidosAseo++;
                                }
                            } else {
                                acumuladootrosAseo = acumuladootrosAseo + valor;
                            }
                        }
                    }
                }

            //}//se quita el cierre del bloque que independizaba solo el alumbrado publico

        escribaTextoDeImpresion(comandocartera);
        escribaTextoDeImpresion(comandofinanciacion);
        int sub = 0;
        if (comandoconceptos.length() > 0) {
            sub = comandoconceptos.length() - 2;
            escribaTextoDeImpresion(comandoconceptos.substring(0, sub));
        }

        if (acumuladootros > 0) {
            fpesos = "$" + String.format("%1$12s", formateo(acumuladootros));
            comando = "Otros Conceptos                        " + fpesos;//+"\r\n";
            escribaTextoDeImpresion(comando);
            totalconceptosvalidos++;
        }

        if (acumuladootrosAseo > 0) {
            fpesos = "$" + String.format("%1$12s", formateo(acumuladootros));
            comandoconceptosAseo += "Otros Conceptos Aseo     " + fpesos;//+"\r\n";
            totalconceptosvalidosAseo++;
        }

        while (totalconceptosvalidosAseo < 6) {//eran 7 con arreglo son 9
            totalconceptosvalidosAseo++;
            comandoconceptosAseo += "este aseo .." +totalconceptosvalidosAseo+ "\r\n";
        }

        while (totalconceptosvalidos < 7) {//eran 7 con arreglo son 9
            totalconceptosvalidos++;
            escribirLineaEnBlanco(1);
        }
        //se incluyen las dos lineas que ya no se imprimen por presentadion
        comando = ". . . \r\n .";
        escribaTextoDeImpresion(comando);

        if (sumarbloqueenergia < 0)
            fpesos = String.format("%1$13s", "0");
        else
            fpesos = String.format("%1$14s", formateo(sumarbloqueenergia));

        comando = fpesos;//+"\r\n";
        escribaTextoDeImpresion(comando);
        escribeResumenTiempo(  "Finaliza Impresion de conceptos cobrados |" + VariablesGlobales.registroactual);

        return (1);
    }

    int generarTextosHistoricoConsumostrimestral() {
        //CAMBIAR PARA EBSA
        return (1);
    }

    private void generarTextosSubsidioContribuciones() {
        String formatocenergia;
        double contribucionenergia;
        double porcentaje;
        double valorconsumo;
        double totalreal;
        String formatopesos3;
        String comando;

        escribeResumenTiempo(  "Inicia proceso de Impresion de subcidio contribucion|" + VariablesGlobales.registroactual);

        contribucionenergia = parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA());

        buscarPrecioFacturado();
        valorconsumo = (float) (variables.totalconsumoperiodo);

        if (noavanzalinea == 0) {
        }
        noavanzalinea = 0;
        if (valorconsumo == 0) {
            variables.valorfacturadoenergia = "$" + String.format("%1$10s", formateo(variables.valorconsumo2));//String.Format("{0:#,###,###;###,###;0.##}", parseStringToDouble(variables.valorconsumo2)).ToString().PadLeft(20, ' ');
            formatopesos3 = "$" + String.format("%1$10s", formateo(variables.valorconsumo2));//String.Format("{0:#,###,###;###,###;0.##}", parseStringToDouble(variables.valorconsumo2)).ToString().PadLeft(20, ' ');
            comando = "          " + formatopesos3;
            escribaTextoDeImpresion(comando);
            totalreal = valorconsumo;
            formatopesos3 = "$" + String.format("%1$10s", formateo(totalreal));
            comando = formatopesos3;
            escribaTextoDeImpresion(comando);
            return;
        }
        comando = "                  " + variables.valorfacturadoenergia;
        if (contribucionenergia == 0) {
            variables.valorfacturadoenergia = String.format("%1$10s", formateo(variables.valorconsumo2));//String.Format("{0:#,###,###;###,###;0.##}", parseStringToDouble(variables.valorconsumo2)).ToString().PadLeft(20, ' ');
            formatocenergia = "            ";
            comando = " 00";

            totalreal = variables.valorconsumo2;
        } else if (contribucionenergia < 0) {
            contribucionenergia = -1 * contribucionenergia;
            totalreal = valorrango1 + contribucionenergia;
            formatocenergia = "$" + String.format("%1$10s", formateo(contribucionenergia));//String.Format("{0:#,###,###;###,###;0.##}", contribucionenergia).ToString().PadLeft(9, ' ');

            variables.valorfacturadoenergia = "$" + String.format("%1$10s", formateo(variables.valorconsumo2));//String.Format("{0:#,###,###;###,###;0.##}", parseStringToDouble(variables.valorconsumo2)).ToString().PadLeft(20, ' ');

            comando = "" + infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION().substring(0,6) + " " + "  <" + formatocenergia + ">";//+"\r\n";
            totalreal = (variables.valorconsumo2) - contribucionenergia;
        } else {
            totalreal = valorrango1 - contribucionenergia;
            variables.valorfacturadoenergia = String.format("%1$10s", formateo(variables.valorconsumo2));//String.Format("{0:#,###,###;###,###;0.##}", parseStringToDouble(variables.valorconsumo2)).ToString().PadLeft(20, ' ');
            formatocenergia = String.format("%1$10s", formateo(contribucionenergia));//String.Format("{0:#,###,###;###,###;0.##}", contribucionenergia).ToString().PadLeft(9, ' ');

            comando = "  " + infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION() + "    " + formatocenergia;// porcentaje.ToString("#,##0.00;(#,##0.00);Zero").Trim().PadLeft(46, ' ')
            totalreal = variables.valorconsumo2 + contribucionenergia;
        }

        escribaTextoDeImpresion(comando);
        formatopesos3 = String.format("%1$10s", formateo(totalreal));//String.Format("{0:#,###,###;###,###;0.##}", totalreal).ToString().PadLeft(20, ' ');
        comando = "$" + formatopesos3;
        escribaTextoDeImpresion(comando);
        escribeResumenTiempo(  "Finaliza Inicia proceso de Impresion de subsidio contribucion|" + VariablesGlobales.registroactual);
    }

    private int buscarPrecioFacturado() {
        int cantidadconceptos;
        int punteroconceptos;
        infoCobrosLiquidados.abrir_TablaCobrosRealizados(infoCobrosLiquidados.getArchivo_TablaCobrosRealizados());//ax nuevo

        punteroconceptos = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_primercobro().trim());
        cantidadconceptos = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_nrocobros().trim());
        variables.valorfacturadoenergia = "";
        variables.totalconsumoperiodo = 0;
        variables.valorconsumo = 0.00;
        while (cantidadconceptos > 0) {
            --cantidadconceptos;
            infoCobrosLiquidados.lectura_TablaCobrosRealizados(punteroconceptos++);
            if (infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().equals(" 21  ")) {
                variables.totalconsumoperiodo = variables.totalconsumoperiodo
                        + Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
                variables.consumoenergiaactual = infoCobrosLiquidados.gettablaCobrosRealizados_VALOR();
                break;
            }
        }

        infoCobrosLiquidados.Cerrar_TablaCobrosRealizados();
        return 1;
    }

    int generarTextosHistoricoConsumos() {
        String fpesos = "";
        String fpesos1 = "";
        String comando = "";
        int apuntartarifa1 = 1;
        int apuntartarifa2 = 0;
        double VariableLiquidacionConsumo = 0;
        LiquidacionConsumo1 = "     ";//activa linea1
        LiquidacionConsumo2 = "     ";//reactiva 1
        LiquidacionConsumo3 = "     ."; // activa linea 4
        LiquidacionConsumo4 = "     .."; //reactiva linea 2
        variables.valorconsumo2 = 0;
//CAMBIAR PARA EBSA
        //aqui debemos mirar la reorganizacion de la impresion

        comando = infoClienteEntrada.gettablaEntradaClientes_CSTOG().substring(0,6) +" "+ "\r\n"+
                infoClienteEntrada.gettablaEntradaClientes_CSTOT().substring(0,6) +" " + "\r\n" +
                infoClienteEntrada.gettablaEntradaClientes_CSTOPR().substring(0,6) +" "
                + "\r\n" + infoClienteEntrada.gettablaEntradaClientes_CSTOD().substring(0,6) +" "
                + "\r\n" + infoClienteEntrada.gettablaEntradaClientes_CSTOR().substring(0,6) +" " + infoClienteEntrada.gettablaEntradaClientes_CSTOCV().substring(0,6) +" " + " "
                + infoClienteEntrada.gettablaEntradaClientes_CSTOCF().substring(0,6) +" "+ infoClienteEntrada.gettablaEntradaClientes_CU();

        escribaTextoDeImpresion(comando);

        return (1);
    }

    /***
     * Ax: Recibe un doble que devuelve como cadena formateada con punto separador de miles y sin decimales
     * @param d
     * @return ejemplo  12456089.13 --> 12.456.089
     */
    private String formateo(double d) {
        NumberFormat n = NumberFormat.getNumberInstance(Locale.GERMAN);
        n.setMaximumFractionDigits(0);
        return n.format(d);
    }

    private String reemplazarDatos(String cadena) { //Ax: se comenta porque hay error en parseo doble por las comas 12,23
        return cadena;
    }

    private void generarArchivoCabecera(String textoImpresion) {
        if (bufferImpresion != null) {
            bufferImpresion.setLength(0);
            bufferImpresion.append(textoImpresion);
            return;
        }

        String nombreDeArchivoImpresion = VariablesGlobales.directorioactual + "/DatosDeEntrada/imprimir.txt";

        File file = new File(nombreDeArchivoImpresion);

        if (file.exists())
            file.delete();

        try {
            RandomAccessFile escribirImpresion = new RandomAccessFile(nombreDeArchivoImpresion, "rw");
            escribirImpresion.seek(escribirImpresion.length());
            escribirImpresion.writeBytes(textoImpresion);
            escribirImpresion.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean generarTextosMedidor() {
        int contador, apuntador, procesos;
        String causadesc;
        String comando = "";
        int TieneMasDeUnMedidor = 0;
        int MEDIDORESIMPRESOS = 0;
        escribeResumenTiempo(  "Inicia generar textos medidor|" + VariablesGlobales.registroactual);
        contador = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores().trim());
        apuntador = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_primermedidor().trim());
        medidorSalida.lectura_TablaContadorSalida(apuntador);
        infoMedidorEntrada.lectura_TablaMedidorEntrada(apuntador);
        procesos = 0;
        causadesc = " 0: Toma exitosa.";
        causadesc2 = " 0: Toma exitosa.";

        if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("003"))
            causadesc = " 0: Toma con Novedad. Se Visitara";
        if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().trim().equals("P")) {
            causadesc = " 0: Toma EstudioPromediado";
        }
        if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("001"))
            causadesc = " 0: Toma con Analisis Alto";
        if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("002"))
            causadesc = " 0: Toma Subsistencia Alto";
        if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("010") ||
                infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("011") ||
                infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("010"))
            causadesc = " 0: Toma Exitosa BAJO";

        if (contador > 1)
            TieneMasDeUnMedidor = contador;

        while (contador > 0) {
            procesos++;
            medidorSalida.lectura_TablaContadorSalida(apuntador);
            infoMedidorEntrada.lectura_TablaMedidorEntrada(apuntador);

            if (parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()) == 1) {
                if (parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_obsercorte()) > 0) {
                    if (anomaliaDeLectura.abrir_AnomaliaDeNoLectura(anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura())) {
                        anomaliaDeLectura.buscarbinario_AnomaliaDeNoLectura(infoMedidorEntrada.gettablaMedidorEntrada_obsercorte().trim());
                        anomaliaDeLectura.Cerrar_AnomaliaDeNoLectura();
                    }

                    if (anomaliaDeLectura.getEncontro_AnomaliaDeNoLectura() > 0) {
                        if (TieneMasDeUnMedidor != 1)
                            causadesc = anomaliaDeLectura.getanomaliaDeNoLectura_CODIGO() + "  " + anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION().substring(0, 25);
                        else
                            causadesc2 = anomaliaDeLectura.getanomaliaDeNoLectura_CODIGO() + "  " + anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION().substring(0, 25);
                    } else {
                        if (!infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("0")) {
                            causadesc = infoMedidorEntrada.gettablaMedidorEntrada_obsercorte() + " Verificar tabla Causas";
                        }
                    }
                }
            } else {
                if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().length() > 0) {
                    if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("40"))
                        TieneCausal40 = 1;

                    if (parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim()) > 0) {
                        if (anomaliaDeLectura.abrir_AnomaliaDeNoLectura(anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura())) {
                            anomaliaDeLectura.buscarbinario_AnomaliaDeNoLectura(infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA());
                            anomaliaDeLectura.Cerrar_AnomaliaDeNoLectura();
                        }

                        if (anomaliaDeLectura.getEncontro_AnomaliaDeNoLectura() > 0) {
                            if (TieneMasDeUnMedidor != 1)
                                causadesc = anomaliaDeLectura.getanomaliaDeNoLectura_CODIGO() + "  " + anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION().substring(0, 25);
                            else
                                causadesc2 = anomaliaDeLectura.getanomaliaDeNoLectura_CODIGO() + "  " + anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION().substring(0, 25);
                        } else {
                            if (!infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("0")) {
                                if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("28")) {
                                    causadesc = infoMedidorEntrada.gettablaMedidorEntrada_obsercorte() + "  PARA VERIFICAR      ";
                                } else {
                                    causadesc = infoMedidorEntrada.gettablaMedidorEntrada_obsercorte() + "  Verificar tabla     ";
                                }
                            }
                        }
                    }
                }
                TieneMasDeUnMedidor--;
            }

            int numeroregistros = 0;
            int TieneMasDeDosMedidores = 0;
            if (Integer.parseInt(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores()) > 1) {
                numeroregistros = Integer.parseInt(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores());
                TieneMasDeDosMedidores = 2;
            } else {
                infoRegistroSalida.lectura_TablaRegistroSalida(parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()));
                infoRegistroEntrada.lectura_TablaRegistroDeEntrada(parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()));
                numeroregistros = Integer.parseInt(infoMedidorEntrada.gettablaMedidorEntrada_Nroregistros().trim());
            }
            //para mejorar por el efecto de dos medidores
            int registrosverificados = 0;
            int imprimicontadores = 0;
            String ConsumoPromedioAImprimir = "";

            while (numeroregistros > 0) {
                if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().trim().equals("N")) {
                    ConsumoPromedioAImprimir = infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim();
                } else {
                    ConsumoPromedioAImprimir = infoRegistroEntrada.gettablaRegistroDeEntrada_promedioNormalizado().trim();
                }
                if (TieneMasDeDosMedidores > 1) {
                    infoMedidorEntrada.lectura_TablaMedidorEntrada(Integer.parseInt(infoClienteEntrada.gettablaEntradaClientes_primermedidor()) + registrosverificados);
                    infoRegistroSalida.lectura_TablaRegistroSalida(parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()));
                    infoRegistroEntrada.lectura_TablaRegistroDeEntrada(parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()));
                } else {
                    infoRegistroSalida.lectura_TablaRegistroSalida(parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()) + registrosverificados);
                    infoRegistroEntrada.lectura_TablaRegistroDeEntrada(parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()) + registrosverificados);
                }
                if (numeroregistros <= 2) {
                    if (Integer.parseInt(infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()) == 0) {
                        if (infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim().equals("")) {
                            if (!infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim().equals("")) {
                                infoRegistroSalida.settablaRegistroSalida_lecturatomada(String.valueOf(parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior()) + parseStringToInteger(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim())));
                                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";DOS REGISTRADORES ;" + getPhoneDate() + "-" + getPhoneHour();
                                escribeResumenTiempo(variableResumenLiquidacion + " " + " DOS REGISTRADORES: Posicion Actual|" + VariablesGlobales.registroactual + " |" + (Integer.parseInt(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()) + registrosverificados));
                                infoRegistroSalida.escribir_TablaRegistroSalida(Integer.parseInt(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()) + registrosverificados);
                            }
                        }
                        lecturaTomada1 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();
                    } else {
                        lecturaTomada1 = infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte();
                    }
                    //if (Integer.parseInt(InfoMedidorEntrada.ECONTADNROREGISTROS)>1 && InfoRegistroEntrada.EREGISTTIPOENERGIA=="R")
                    if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R")) {
                        if (!infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X")) {
                            //hacer la forzada para ingresar las medidas de la reactiva en su posicion
                            if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().length() == 0 || infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("7"))//90
                            {
                                //Modificado para validar lo del consumo multiple con activa y reactiva
                                //cambio para incluir la lectura anterior=   MedidorSalida.marca,MedidorSalida.numero,Convert.ToDouble(eregistr.lecturaanterior),Convert.ToDouble(sregistr.lecturatomada),
                                comando = String.format("%1$-12s", infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim()) + "  " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA().substring(0, 3) + "    " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia() + "   " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().substring(0, 8) + "  " +
                                        String.format("%1$-8s", String.format("%.0f", Double.parseDouble(lecturaTomada1))) + " " +
                                        String.format("%1$-5s", ConsumoPromedioAImprimir.trim()) + "  " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().substring(0, 3) + "    " +
                                        String.format("%.0f", Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO3().trim()));
                            } else {
                                comando = String.format("%1$-12s", infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim()) + "  " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA().substring(0, 3) + "    " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia() + "   " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().substring(0, 8) + "  " +
                                        "0        " +
                                        String.format("%1$-5s", ConsumoPromedioAImprimir.trim()) + "  " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().substring(0, 3) + "    " +
                                        String.format("%.0f", Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO3().trim()));
                            }
                        } else {
                                comando = "TIENE    MEDIDOR    RETIRADO                         " + String.format("%1$7s", "" + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal()));//+"\r\n";
                        }
                        //Validar nuevo para cuenta de hospital
                        if (contador < 2) {
                            infoRegistroSalida.lectura_TablaRegistroSalida(parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()) + 1);
                            infoRegistroEntrada.lectura_TablaRegistroDeEntrada(parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro()) + 1);
                        }

                        if (Integer.parseInt(infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()) == 0)
                            lecturaTomada1 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();
                        else
                            lecturaTomada1 = infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte();
                    } else {
                        //proceso para imprimir la activa antes de la reactiva
                        if (!infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X")) {
                            //hacer la forzada para ingresar las medidas de la reactiva en su posicion
                            if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().length() == 0 || infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("7"))//90
                            {
                                //cambio para incluir la lectura anterior=   MedidorSalida.marca,MedidorSalida.numero,Convert.ToDouble(eregistr.lecturaanterior),Convert.ToDouble(sregistr.lecturatomada),

                                comando = String.format("%1$-12s", infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim()) + "  " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA().substring(0, 3) + "    " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia() + "   " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().substring(0, 8) + "  " +
                                        String.format("%1$-8s", String.format("%.0f", Double.parseDouble(lecturaTomada1))) + " " +
                                        String.format("%1$-5s", ConsumoPromedioAImprimir.trim()) + "  " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().substring(0, 3) + "    " +
                                        String.format("%.0f", Double.parseDouble(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO().trim()));
                            } else {
                                comando = String.format("%1$-12s", infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim()) + "  " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA().substring(0, 3) + "    " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia() + "   " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().substring(0, 8) + "  " +
                                        "0       " + "  " +
                                        String.format("%1$-5s", ConsumoPromedioAImprimir.trim()) + "  " +
                                        infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().substring(0, 3) + "    " +
                                        String.format("%.0f", Double.parseDouble(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO().trim()));
                            }
                        } else {
                                comando = "TIENE    MEDIDOR    RETIRADO                         " + String.format("%1$8s", "" + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal().trim()));//+"\r\n";
                        }
                    }
                }

                if (MEDIDORESIMPRESOS < 2) {
                    escribaTextoDeImpresion(comando);
                    MEDIDORESIMPRESOS++;
                }
                ++registrosverificados;
                --numeroregistros;
                imprimicontadores++;
            }

            if (MEDIDORESIMPRESOS < 2) {
                if (registrosverificados < 2) {
                    --contador;
                    ++apuntador;
                } else
                    contador = 0;
            } else
                contador = 0;
        }

        //imprime la activa
        if (MEDIDORESIMPRESOS == 1)
            escribirLineaEnBlanco(1);
        else if (MEDIDORESIMPRESOS == 0) {
            escribirLineaEnBlanco(2);
        }

        ///proceso de inpresion de historia de consumos
        contador = Integer.parseInt(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores());
        apuntador = Integer.parseInt(infoClienteEntrada.gettablaEntradaClientes_primermedidor());
        procesos = 0;
        //descomentar
        escribeResumenTiempo(  "Fin cabecera y arranca los historiales|" + VariablesGlobales.registroactual);
        consumos_historicos();
        comando = mesesperiodos + "    " + causadesc;
        escribaTextoDeImpresion(comando);
        //nueva linea para los años del periodo
        comando = anosperiodos;
        escribaTextoDeImpresion(comando);
        if (Integer.parseInt(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores()) > 1)
            comando = consumosperiodos.replace(".", ",");//+ "    " + causadesc2
        else
            comando = consumosperiodos.replace(".", ",");

        escribaTextoDeImpresion(comando);
        escribeResumenTiempo(  "Termina los Historiales|" + VariablesGlobales.registroactual);

        return (true);
    }

    private void escribirLineaEnBlanco(int cnt) {
        String comando;
        while (cnt > 0) {
            cnt--;
            comando = " ";
            escribaTextoDeImpresion(comando);
        }
    }

    private void escribaTextoDeImpresion(String textoImpresion) {
        textoImpresion += "\r\n";
        if (bufferImpresion != null) {
            bufferImpresion.append(textoImpresion);
            return;
        }

        String nombreDeArchivoImpresion = VariablesGlobales.directorioactual + "/DATOSDEENTRADA/IMPRIMIR.TXT";

//
//        if (directory.exists())
//            nombreDeArchivoImpresion = VariablesGlobales.directorioactual + "/DatosDeEntrada/"

        try {
            RandomAccessFile escribirImpresion = new RandomAccessFile(nombreDeArchivoImpresion, "rw");
            escribirImpresion.seek(escribirImpresion.length());
            escribirImpresion.writeBytes(textoImpresion);
            escribirImpresion.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void generarTextoInformacionBasica() {
        int dias_ahora;
        String fecha_tomada = "";
        fecha_vencimiento = "";
        fecha_corte = "";
        int salir = 0;

        String cadenaestrato12;
        double totalprestacion = 0;
        TieneCausal40 = 0;

        //preguntar por saltos de linea
        if (!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("L") || !infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("")) {
            Date today = FechaTrabajo.hoy(); // vencimiento y corte desde la fecha de trabajo (Administrador o Global)
            Log.e("error", "entra 1. ");
            dias_ahora = dias;
            Log.e("error", "entra 1.1 " + dias);

            int dias_habiles = 0;
            Date fecha_Buscar = today;//sumarRestarDiasFecha(today, dias_ahora);
            while (salir == 0) {
                fecha_Buscar = sumarRestarDiasFecha(fecha_Buscar, 1);//antes dias_ahora
                Log.e("error", "entra 1.2 " + fecha_Buscar);

                Calendar calendar2 = Calendar.getInstance();

                calendar2.setTime(fecha_Buscar);

                String mes = "" + (calendar2.get(Calendar.MONTH) + 1);
                String dia = "" + calendar2.get(Calendar.DAY_OF_MONTH);

                if (dia.length() == 1) {
                    dia = "0" + dia;
                }

                if (mes.length() == 1) {
                    mes = "0" + mes;
                }

                fecha_tomada = "" + calendar2.get(Calendar.YEAR) + mes + dia;
                Log.e("error", "entra 1.3 " + fecha_tomada);

                if (!abrirFestivos(fecha_tomada)) {
                    dias_habiles++;
                    dias_ahora++;
                    if ((dias - 2) == dias_habiles)
                        salir = 1;
                } else {
                }
            }

            Log.e("error", "entra 1.4 " + fecha_tomada);
            fecha_vencimiento = fecha_tomada.trim();
            salir = 0;
            dias_ahora = dias_ahora + 1;
            Date fecha_Buscar2 = fecha_Buscar;

            while (salir == 0) {
                fecha_Buscar = sumarRestarDiasFecha(fecha_Buscar, 1);
                Log.e("error", "entra 2.1 " + fecha_Buscar);

                Calendar calendar3 = Calendar.getInstance();
                calendar3.setTime(fecha_Buscar);

                String mes = "" + (calendar3.get(Calendar.MONTH) + 1);
                String dia = "" + calendar3.get(Calendar.DAY_OF_MONTH);

                if (dia.length() == 1) {
                    dia = "0" + dia;
                }
                if (mes.length() == 1) {
                    mes = "0" + mes;
                }

                fecha_tomada = "" + calendar3.get(Calendar.YEAR) + mes + dia;
                Log.e("error", "entra 2.2 " + fecha_tomada);

                if (!abrirFestivos(fecha_tomada))
                    salir = 1;
                //else
            }

            fecha_corte = fecha_tomada.trim();
            Log.e("error", "entra 2.3 " + fecha_tomada);

            infoClienteSalida.settablaClienteSalida_fechavence(fecha_vencimiento.substring(6) + "/" + fecha_vencimiento.substring(4, 6) + "/" + fecha_vencimiento.substring(0, 4));
            infoClienteSalida.settablaClienteSalida_fechacorte(fecha_corte.substring(6) + "/" + fecha_corte.substring(4, 6) + "/" + fecha_corte.substring(0, 4));
            infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
        } else {
            Log.e("error", "entra 3 ");
            fecha_vencimiento = infoClienteSalida.gettablaClienteSalida_FECHAVENCE().substring(6, 10) + infoClienteSalida.gettablaClienteSalida_FECHAVENCE().substring(3, 5) + infoClienteSalida.gettablaClienteSalida_FECHAVENCE().substring(0, 2);
            fecha_corte = infoClienteSalida.gettablaClienteSalida_FECHACORTE().substring(6, 10) + infoClienteSalida.gettablaClienteSalida_FECHACORTE().substring(3, 5) + infoClienteSalida.gettablaClienteSalida_FECHACORTE().substring(0, 2);
        }

        String cadenanivel;
        String comando;

        if (municipio.abrir_TablaMunicipios(municipio.getArchivo_TablaMunicipios())) {
            municipio.buscarbinario_TablaMunicipios(infoClienteEntrada.gettablaEntradaClientes_Municipio());//validar sino cambiarlo
            municipio.Cerrar_TablaMunicipios();
        }

        if (tablaClaseServicio.abrir_TablaClaseServicio(tablaClaseServicio.getArchivo_TablaClaseServicio())) {
            tablaClaseServicio.buscarSecuencial_TablaClaseServicio(infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio());
            tablaClaseServicio.Cerrar_TablaClaseServicio();
        }

        if (variables.facturapreimpresa > 0)
            comando = tablaClaseServicio.gettablaClaseServicio_DESCRIPCION().substring(0, 15);//+"\r\n";
        else
            comando = tablaClaseServicio.gettablaClaseServicio_DESCRIPCION().substring(0, 17);//+"\r\n";

        escribaTextoDeImpresion(comando);
        //nuevo ajuste de la presentacion en la factura ojo
        ///incluir periodo en ves de telefono y quisas cambiar referencia por solo cuenta
        //esto es nuevo
        variables.amd = infoClienteEntrada.gettablaEntradaClientes_mes();//medidorSalida.gettablaContadorSalida_FECHALECTURA()
        Log.e("error", "basico 12-- " + variables.amd);
        if (variables.amd.trim().length() == 0) {
            variables.amd = medidorSalida.gettablaContadorSalida_FECHALECTURA();
        }

        convertirFormatoDeFecha(variables.amd, variables.fechahoy, mesenformato, "AMD");

        //fin de lo nuevo

        if (infoClienteEntrada.gettablaEntradaClientes_Nrofactura().trim().length() < 15) {
            comando = "       " + infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(1, 15) + "\r\n" +
                    infoClienteEntrada.gettablaEntradaClientes_Nombre().substring(0, 30) + "             " + variables.mesenformato;//+"\r\n";
        } else {
            comando = "       " + infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(1, 15) + "\r\n" +
                    infoClienteEntrada.gettablaEntradaClientes_Nombre().substring(0, 30) + "             " + variables.mesenformato;//+"\r\n";
        }
        escribaTextoDeImpresion(comando);

        if (variables.facturapreimpresa > 0)
            comando = infoClienteEntrada.gettablaEntradaClientes_Direccion().substring(0, 30);//+"\r\n";
        else
            comando = infoClienteEntrada.gettablaEntradaClientes_Direccion().substring(0, 30);//+"\r\n";
        escribaTextoDeImpresion(comando);

        switch (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Estrato().trim())) {
            case 1:
                cadenaestrato12 = "1 B.Bajo";
                break;
            case 2:
                cadenaestrato12 = "2 Bajo  ";
                break;
            case 3:
                cadenaestrato12 = "3 M.Bajo";
                break;
            default:
            case 4:
                cadenaestrato12 = "4 Medio ";
                break;
            case 5:
                cadenaestrato12 = "5 M.Alto";
                break;
            case 6:
                cadenaestrato12 = "        ";
                break;
        }
//cambiar esto para que sepresente la factura aqui y reducir laruta

        String NroFactura = "";
        String RutaPrincipal = infoClienteEntrada.gettablaEntradaClientes_Ruta().substring(0, 3) + "-" + infoClienteEntrada.gettablaEntradaClientes_Ruta().substring(infoClienteEntrada.gettablaEntradaClientes_Ruta().length() - 9, infoClienteEntrada.gettablaEntradaClientes_Ruta().length());
        if (infoClienteEntrada.gettablaEntradaClientes_Nrofactura().trim().length() < 15) {
            NroFactura = infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(0, 5) + "" + infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(5, 15);
        } else {
            NroFactura = infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(0, 6) + "" + infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(6, 15);
        }

        if (variables.facturapreimpresa > 0) {
//            comando = infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "  " + infoClienteEntrada.gettablaEntradaClientes_Ruta() + "   "
            comando = NroFactura + " " + RutaPrincipal + " "
                    + municipio.gettablaMunicipios_DESCRIPCION().substring(0, 15) + "  " + infoClienteEntrada.gettablaEntradaClientes_Ciclo() + "   " + cadenaestrato12;//+"\r\n";
        } else {
            //        comando = infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "  " + infoClienteEntrada.gettablaEntradaClientes_Ruta() + "   "
            comando = NroFactura + " " + RutaPrincipal + " "
                    + municipio.gettablaMunicipios_DESCRIPCION().substring(0, 15) + "  " + infoClienteEntrada.gettablaEntradaClientes_Ciclo() + "   " + cadenaestrato12;//+"\r\n";
        }
        escribaTextoDeImpresion(comando);

        if (!infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().equals("X")) {
            //cambio para incluir la lectura anterior=   MedidorSalida.marca,MedidorSalida.numero,Convert.ToDouble(eregistr.lecturaanterior),Convert.ToDouble(sregistr.lecturatomada),

                comando = infoClienteEntrada.gettablaEntradaClientes_Nodoconexion() + "    " + infoClienteEntrada.gettablaEntradaClientes_Nodocircuito().substring(0, 8) + "        " + infoClienteEntrada.gettablaEntradaClientes_grupo().substring(0, 7) +
                        "                " + infoClienteEntrada.gettablaEntradaClientes_cargainstalada();//+"\r\n";
        } else {
                comando = infoClienteEntrada.gettablaEntradaClientes_Nodoconexion() + " " +
                        infoClienteEntrada.gettablaEntradaClientes_Nodocircuito().substring(0, 8) + "  " +
                        infoClienteEntrada.gettablaEntradaClientes_grupo() + "  " + //verificar
                        infoClienteEntrada.gettablaEntradaClientes_cargainstalada()
                        + "      " +
                        "00000000"+" " +
                        "00000000"+  " " +
                        "00000000";
        }

        escribaTextoDeImpresion(comando);
        //modificado victor
            comando = infoClienteEntrada.gettablaEntradaClientes_Desmaximoadmisible().replace(".", ",") + "   " + infoClienteEntrada.gettablaEntradaClientes_Descalculado().substring(0, 10).replace(".", ",") + "   "
                    + infoClienteEntrada.gettablaEntradaClientes_Fescalculado().substring(0, 10).replace(".", ",") + "  " + infoClienteEntrada.gettablaEntradaClientes_Fesmaximoadmisible().replace(".", ",") + "    " +
                    infoClienteEntrada.gettablaEntradaClientes_Fesmaximoadmisible().substring(0, 6).replace(".", ",") + " " + totalprestacion;//+"\r\n";
        escribaTextoDeImpresion(comando.replace(".", ","));

        Log.e("INFO", "variables.amd_1: " + variables.amd + " | variables.fechahoy:" + variables.fechahoy + " | mesenformato: " + mesenformato);
        convertirFormatoDeFecha(variables.amd, variables.fechahoy, mesenformato, "AMD");
        Log.e("INFO", "variables.amd_2: " + variables.amd + " | variables.fechahoy:" + variables.fechahoy + " | mesenformato: " + mesenformato);

        variables.nuevafecha = variables.amd.length() >= 6 ? variables.amd.substring(0, 6) : variables.amd;
        if (infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior().trim().equals(""))
            infoMedidorEntrada.settablaMedidorEntrada_Fechalectanterior("01/01/2024");

        variables.amd = infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior();

        convertirFormatoDeFecha(infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior(), variables.fechahoy, mesenformato, "D/M/A");
        comando = variables.fechahoy.substring(0, 7) + variables.fechahoy.substring(9, 11) + " a ";

        variables.amd = medidorSalida.gettablaContadorSalida_FECHALECTURA().substring(6, 8) + "/" + medidorSalida.gettablaContadorSalida_FECHALECTURA().substring(4, 6) + "/" + medidorSalida.gettablaContadorSalida_FECHALECTURA().substring(0, 4);
        convertirFormatoDeFecha(variables.amd, fechaanteriorenformato, mesenformato, "D/M/A");
        comando = comando + variables.fechahoy.substring(0, 7) + variables.fechahoy.substring(9, 11);

        int dias = (int) (variables.calcularNumerodeDias(infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior().substring(6, 10) + infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior().substring(3, 5) + infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior().substring(0, 2)));
        dias = variables.diashoy - dias;

        //antes dias
        comando = comando + "      " + "  " + "           " +
                fecha_vencimiento.substring(6, 8) + "/" + fecha_vencimiento.substring(4, 6) + "/" + fecha_vencimiento.substring(0, 4) +
                "   " + fecha_corte.substring(6, 8) + "/" + fecha_corte.substring(4, 6) + "/" + fecha_corte.substring(0, 4);//+"\r\n";

        escribaTextoDeImpresion(comando);
    }

    int convertirFormatoDeFecha(String amd, String buff, String mesenformato, String tipo) { //Ax: todo :  inseguro,   revisar
        String mes;
        variables.mesenformato = "";

        try {
            if (tipo.equals("AMD") && amd.length() == 8) {
                mes = variables.amd.substring(4, 6);
            } else if (tipo.equals("AMD") && amd.length() > 8) {
                mes = amd.substring(3, 5);
            } else if (tipo.equals("D/M/A")) {
                mes = amd.substring(3, 5);
            } else {
                Log.e("error", "toma valor de [" + amd + "]");
                mes = variables.amd.substring(0, 2);//ax ojo!  mes puede ser 20
                Log.e("error", "toma valor en 2 de [" + mes + "]");
            }

            switch (parseStringToInteger(mes)) {
                case 1:
                    buff = "/ENE/";
                    variables.mesenformato = "ENERO/";
                    break;
                case 2:
                    buff = "/FEB/";
                    variables.mesenformato = "FEBRERO   /";
                    break;
                case 3:
                    buff = "/MAR/";
                    variables.mesenformato = "MARZO     /";
                    break;
                case 4:
                    buff = "/ABR/";
                    variables.mesenformato = "ABRIL     /";
                    break;
                case 5:
                    buff = "/MAY/";
                    variables.mesenformato = "MAYO      /";
                    break;
                case 6:
                    buff = "/JUN/";
                    variables.mesenformato = "JUNIO     /";
                    break;
                case 7:
                    buff = "/JUL/";
                    variables.mesenformato = "JULIO     /";
                    break;
                case 8:
                    buff = "/AGO/";
                    variables.mesenformato = "AGOSTO    /";
                    break;
                case 9:
                    buff = "/SEP/";
                    variables.mesenformato = "SEPTIEMBRE/";
                    break;
                case 10:
                    buff = "/OCT/";
                    variables.mesenformato = "OCTUBRE   /";
                    break;
                case 11:
                    buff = "/NOV/";
                    variables.mesenformato = "NOVIEMBRE /";
                    break;
                case 12:
                    buff = "/DIC/";
                    variables.mesenformato = "DICIEMBRE /";
                    break;
                default:

                    return 0;
            }
        } catch (Exception ex) {
            ex.getStackTrace();
        }

        if (tipo.equals("AMD")) {
            if (amd.length() == 2) {
                variables.mesenformato = variables.mesenformato + "   " + infoClienteEntrada.gettablaEntradaClientes_anio(); // Se extraen los campos de annio, mes y dia de la variable amd
            } else {
                variables.fechahoy = variables.amd.substring(6, 8) + buff + variables.amd.substring(0, 4); // Se extraen los campos de annio, mes y dia de la variable amd
                variables.mesenformato = variables.mesenformato + "   " + variables.amd.substring(4, 6); // Se extraen los campos de annio, mes y dia de la variable amd
            }
        } else if (tipo.equals("D/M/A")) {
            variables.fechahoy = amd.substring(0, 2) + buff + amd.substring(6, 10); // Se extraen los campos de annio, mes y dia de la variable amd

            variables.mesenformato = variables.mesenformato + "   " + amd.substring(8, 10); // Se extraen los campos de annio, mes y dia de la variable amd
        } else {
            variables.fechahoy = variables.amd.substring(6, 8) + buff + variables.amd.substring(0, 4); // Se extraen los campos de annio, mes y dia de la variable amd

            mesenformato = mesenformato + "   " + variables.amd.substring(4, 6); // Se extraen los campos de annio, mes y dia de la variable amd
        }
        return 1;
    }

    // ------------------------------------------------------------------ cerrar automático

    /** Causal con la que Cerrar automático cierra las cuentas sin leer. */
    private String causalCierre = "";

    /**
     * Menú Cerrar automático (Supervisor, Administrador y Global): escoge una causal de no lectura y con ella
     * liquida todas las cuentas de la ruta que siguen sin leer, igual que la liquidación automática hace con las
     * cuentas que traen causal.
     */
    private void cerrarAutomatico() {
        if (!TipoOperador.esPrivilegiado(nivelOperador)) {
            mensajeT("Solo un supervisor, un administrador o Global puede cerrar la ruta", msgCorto);
            return;
        }
        try {
            DialogoCausas.mostrar(this, VariablesGlobales.directorioactual + "/DATOSDEENTRADA/CAUSA_NL.TXT",
                    new DialogoCausas.Callback() {
                        @Override
                        public void alElegir(String snumero) {
                            confirmarCierreAutomatico(snumero);
                        }

                        @Override
                        public void alCancelar() {
                        }
                    });
        } catch (Exception e) {
            mensajeT("Error al abrir las causas de no lectura " + e.getMessage(), msgLargo);
        }
    }

    private void confirmarCierreAutomatico(String snumero) {
        String elegido = snumero == null ? "" : snumero;
        if (AnomaliaDeNoLectura.normalizarCodigo(elegido).equals("0") || elegido.trim().isEmpty()) {
            mensajeT("Escoja una causal de no lectura", msgCorto);
            return;
        }
        AnomaliaDeNoLectura tabla = new AnomaliaDeNoLectura();
        tabla.setArchivo_AnomaliaDeNoLectura(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/CAUSA_NL.TXT");
        if (tabla.abrir_AnomaliaDeNoLectura(tabla.getArchivo_AnomaliaDeNoLectura())) {
            tabla.buscarbinario_AnomaliaDeNoLectura(elegido);
            tabla.Cerrar_AnomaliaDeNoLectura();
        }
        if (tabla.getEncontro_AnomaliaDeNoLectura() == 0) {
            mensajeT("Anomalia no existe en la Tabla" + System.lineSeparator() + elegido.trim(), msgCorto);
            return;
        }
        final String causa = tabla.getanomaliaDeNoLectura_CODIGO().trim();
        String descripcion = DialogosLectura.oracion(tabla.getanomaliaDeNoLectura_DESCRIPCION());
        DialogosLectura.builder(this)
                .setTitle("Cerrar automático")
                .setMessage("Todas las cuentas que siguen sin leer se cierran con la causal " + causa + " · " + descripcion
                        + "." + System.lineSeparator() + System.lineSeparator() + "No se puede deshacer. ¿Continuar?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Cerrar cuentas", (d, w) -> {
                    causalCierre = causa;
                    escribeResumenTiempo("Cerrar automatico causa " + causa + "|" + nivelOperador);
                    // Mismo arranque que la liquidación automática: sin impresión ni foto (MODO AUTO).
                    MODO = "AUTO";
                    myThread.interrupt();
                    ColaImpresion.esperarVacia(3000);
                    VariablesGlobales.btPrintService.stop();
                    msgAdmon = "Cerrando cuentas sin leer";
                    mensajeAdm(MenuDeLiquidacion.this);
                    TaskHelper.execute(new AsyncCallWS(), "cerrarautomatico");
                })
                .show();
    }

    /** Recorre los medidores de la ruta y a los que siguen sin leer les pone la causal (en segundo plano). */
    private String cerrarCuentasSinLeer(String causa) {
        int cerradas = 0;
        procesandoenvioenHilos_CPCAN = 1;//evita envios
        procesandoenvioenHilos = 1;//evita envios
        conexionGPRSActiva = 1;//evita envios
        salirse = true;//evita el dowork
        try {
            abrirArchivosDeFacturacion();
            int total = infoRegistroSalida.getTotal_TablaRegistroSalida();
            for (int r = 1; r <= total; r++) {
                VariablesGlobales.registroactual = r;
                leerInformacionUsuario(1);
                // Una vez por medidor, en su primer registro (como la automática busca cuenta + contador).
                if (parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro().trim()) != r) continue;
                String ind = infoClienteSalida.gettablaClienteSalida_INDFACTURACION();
                if (ind.equals("F") || ind.equals("K")) continue;
                visualizarInformacionCliente(0);
                variableTomarDatosLectura = false;
                if (validarEstadoRegistro(VariablesGlobales.registroactual, "") != 0) continue;
                limpiarTarifaReactivaSiCambiaCuenta(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim());
                indicadorManual = 1;
                if (ingresarAnomaliaNoLectura(0, causa) == 1) {
                    procesarLectura(0, 0, "", causa);
                    cerradas++;
                }
                variableTomarDatosLectura = false;
            }
            cerrarArchivosFacturacion();
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]cerrarCuentasSinLeer(); " + ex);
            return "ERROR|No se terminó de cerrar: " + ex.getMessage() + System.lineSeparator() + "Cuentas cerradas: " + cerradas;
        } finally {
            salirse = false;
            indicadorManual = 0;
            MODO = "";
            FECHAFACTURADA = "";
            procesandoenvioenHilos_CPCAN = 0;
            procesandoenvioenHilos = 0;
            conexionGPRSActiva = 0;
        }
        return "INFO|Cuentas cerradas con la causal " + causa + ": " + cerradas;
    }

    /** Registros de la cuenta en REGISTRO.SDA (quedan seguidos), en orden. */
    private java.util.List<Integer> registrosDeLaCuenta(String cuenta) {
        java.util.List<Integer> lista = new java.util.ArrayList<>();
        String buscada = cuentaSinCeros(cuenta);
        if (buscada.isEmpty()) return lista;
        infoRegistroSalida.buscarSecuencial_TablaRegistroSalida_cuenta(buscada);
        int total = infoRegistroSalida.getTotal_TablaRegistroSalida();
        for (int r = infoRegistroSalida.encontro_TablaRegistroSalida; r > 0 && r <= total; r++) {
            infoRegistroSalida.lectura_TablaRegistroSalida(r);
            if (!cuentaSinCeros(infoRegistroSalida.gettablaRegistroSalida_CUENTA()).equals(buscada)) break;
            lista.add(r);
        }
        return lista;
    }

    private static String cuentaSinCeros(String cuenta) {
        return cuenta == null ? "" : cuenta.trim().replaceFirst("^0+(?=.)", "");
    }

    /** Lectura anterior del registro cargado como entero; 0 si viene vacía o no es número. */
    private int lecturaAnteriorRegistro() {
        try {
            String anterior = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim();
            return anterior.isEmpty() ? 0 : parseStringToInteger(anterior);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Cuenta directa (medidor X): al cerrar la directa se cierran también los demás registros de la cuenta que siguen
     * sin leer (la reactiva). Con causal, la misma causal y el mismo informe; sin causal (Liquidar medida), con su
     * lectura anterior, es decir, consumo 0. Se hace antes de procesar la directa para que ella sea el último
     * registro: la cuenta se liquida, toma la foto e imprime en el flujo normal. Deja cargada otra vez la directa.
     * Si el registro cargado no es una directa no hace nada.
     */
    private void cerrarRegistrosDeCuentaDirecta(String causa) {
        if (!infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X")) return;
        final int directa = VariablesGlobales.registroactual;
        final String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        final String conCausa = causa == null ? "" : causa.trim();
        final int manualAntes = indicadorManual;
        java.util.List<Integer> otros = registrosDeLaCuenta(cuenta);
        otros.remove(Integer.valueOf(directa));
        if (otros.isEmpty()) return;
        try {
            for (int r : otros) {
                VariablesGlobales.registroactual = r;
                leerInformacionUsuario(1);
                visualizarInformacionCliente(0);
                variableTomarDatosLectura = false;
                if (validarEstadoRegistro(r, "") != 0) continue;
                limpiarTarifaReactivaSiCambiaCuenta(cuenta);
                indicadorManual = 1; // sin dialogos ni foto: la foto e impresion son de la directa
                if (conCausa.isEmpty()) {
                    int anterior = lecturaAnteriorRegistro();
                    procesarLectura(1, 0, String.valueOf(anterior), "XY");
                    escribeResumenTiempo(cuenta + ";directa: registro " + r + " cerrado con la lectura anterior " + anterior);
                } else if (ingresarAnomaliaNoLectura(0, conCausa) == 1) {
                    procesarLectura(0, 0, "", conCausa);
                    if (informeCausalPendiente != null) { // el informe solo se graba en modo manual: se copia
                        infoRegistroSalida.lectura_TablaRegistroSalida(r);
                        infoRegistroSalida.settablaRegistroSalida_informe(informeCausalPendiente);
                        infoRegistroSalida.escribir_TablaRegistroSalida(r);
                    }
                    escribeResumenTiempo(cuenta + ";directa: registro " + r + " cerrado con la causal " + conCausa);
                }
                variableTomarDatosLectura = false;
            }
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]cerrarRegistrosDeCuentaDirecta(" + cuenta + "): " + e);
        } finally {
            indicadorManual = manualAntes;
            variableTomarDatosLectura = false;
            VariablesGlobales.registroactual = directa;
            leerInformacionUsuario(1);
            visualizarInformacionCliente(0);
        }
    }

    /**
     * Liquidacion automatica: las directas (medidor X) de la cuenta que siguen sin leer se cierran con lectura 0.
     * SIEC no manda linea para ellas (en la ruta su consecutivo es X; la linea de SIEC trae el de la reactiva) y la
     * cuenta quedaba incompleta. La reactiva conserva lo que trae SIEC.
     */
    private void cerrarDirectasPendientes(String cuenta) {
        for (int r : registrosDeLaCuenta(cuenta)) {
            VariablesGlobales.registroactual = r;
            leerInformacionUsuario(1);
            if (!infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X")) continue;
            String ind = infoClienteSalida.gettablaClienteSalida_INDFACTURACION();
            if (ind.equals("F") || ind.equals("K")) return;
            visualizarInformacionCliente(0);
            variableTomarDatosLectura = false;
            if (validarEstadoRegistro(r, "") != 0) continue;
            limpiarTarifaReactivaSiCambiaCuenta(cuenta);
            indicadorManual = 1;
            procesarLectura(1, 0, "0", "XY");
            variableTomarDatosLectura = false;
            escribeResumenTiempo(cuenta + ";automatica: directa del registro " + r + " cerrada con lectura 0");
        }
    }

    private String IncluirDatosEnModoAutomatico() {//78000

        int contar = 1;
        int controlliquidacion = 1;
        procesandoenvioenHilos_CPCAN = 1;//evita envios
        procesandoenvioenHilos = 1;//evita envios
        conexionGPRSActiva = 1;//evita envios
        salirse = true;//evita el dowork

        try {
            File ArchivoResumen = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/RESUMEN_REGISTRO.TXT");

            if (!ArchivoResumen.exists()) {
                File ArchivoRutaBackup = new File(VariablesGlobales.directorioactual + "/BACKUPLECTURAS" + nombreBackup + ".SDA");

                if (ArchivoRutaBackup.exists()) {
                    utils.CrearCopia(ArchivoRutaBackup.getAbsolutePath(), ArchivoResumen.getAbsolutePath());
                }
            }

            if (ArchivoResumen.exists()) {
                FileReader stream3 = new FileReader(ArchivoResumen);
                BufferedReader reader = new BufferedReader(stream3);
                String linea;

                abrirArchivosDeFacturacion();

                String txt_Lectura_Actual = "";
                String separador =";";
                while ((linea = reader.readLine()) != null) {
                    indicadorManual = 1;

                    if (MODO == "MANU" && !modoRetorna) {
                        MostrarAlertDialog("Lectura automática", "¿Sigue el proceso con la lectura automática o en manual?", "liquidacionautomatica");
                    }

                    if (txt_Lectura_Actual.trim().length() > 0)
                        controlliquidacion = parseStringToInteger(txt_Lectura_Actual.trim());
                    if (contar >= controlliquidacion) {
                        if (linea.contains(";")) {
                            separador = ";";
                        } else if (linea.contains("|")) {
                            separador = "\\|";
                        } else {
                            continue;
                        }
                        String[] arr = linea.split(separador,-1);

                        PCODIGO = arr[4] ;//+ String.format("%1$3s", arr[7]).replace(" ", "0")
                        NROCONTADOR = arr[5];
                        IDCONTADOR = arr[6];
                        LECTURAFACTURADA = arr[7];//11
                        CAUSANOLECTURA = arr[8];//12
                        CONSUMOLIQUIDADO = arr[9];//31
                        FECHAFACTURADA = arr.length > 10 ? arr[10].trim() : "";//FECHA_FACTURADA (los días se calculan desde aquí)

//cambiar la busqueda por ahora
                        CuentaDiferencias = PCODIGO.trim(); //tomar la lectura y enviarla a proceso de liquidar factura

                        if ((!LECTURAFACTURADA.trim().equals("0") && !LECTURAFACTURADA.trim().equals("")) || !(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")) {
                            infoRegistroSalida.BuscarSecuencialSregistrosConConcecutivo2(PCODIGO, IDCONTADOR);//NROCONTADOR
                            if (infoRegistroSalida.encontro_TablaRegistroSalida > 0) {
                                VariablesGlobales.registroactual = infoRegistroSalida.encontro_TablaRegistroSalida;//Convert.ToInt32(InfoMedidorEntrada.ECONTADPRIMERREGISTRO);
                                leerInformacionUsuario(1);
                                visualizarInformacionCliente(0);

                                if (infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X"))
                                {
                                    LECTURAFACTURADA="0000000";
                                }

                                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("F") || infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("K"))
                                    continue;

                                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("F") || infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("K"))
                                    continue;
                                //primero si la cadena es mayor a cero se ejecuta

                                if (!LECTURAFACTURADA.trim().equals("0") || !(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")) {
                                    if (LECTURAFACTURADA.trim().equals(""))
                                        LECTURAFACTURADA="0";

                                    txt_Lectura_Actual = parseStringToInteger(LECTURAFACTURADA.trim()) + "";
                                    variableTomarDatosLectura = false;

                                    limpiarTarifaReactivaSiCambiaCuenta(PCODIGO);
                                    if (validarEstadoRegistro(VariablesGlobales.registroactual, "") == 0) {
                                        if ((String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00") ) {
                                            indicadorManual = 1;
                                            procesarLectura(1, 0, txt_Lectura_Actual.trim(), "XY");
                                        } else {
                                            if (!(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00") && !(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("02")) {
                                                indicadorManual = 1;
                                                if (ingresarAnomaliaNoLectura(0, CAUSANOLECTURA.trim()) == 1) {
                                                    procesarLectura(0, 0, "", CAUSANOLECTURA.trim());
                                                }
                                            }
                                        }
                                    }

                                    variableTomarDatosLectura = false;
                                    txt_Lectura_Actual = "";
                                    cerrarDirectasPendientes(PCODIGO); // directas sin linea de SIEC: lectura 0
                                }
                            }
                        }
                    }
                    ++contar;
                }
                reader.close();
                cerrarArchivosFacturacion();
            } else {
                return "INFO|No existe el archivo";
            }
        } catch (IOException ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]IncluirDatosEnModoAutomatico(); " + ex.getMessage());
            MODO = ""; // tambien si la liquidacion automatica falla
            FECHAFACTURADA = ""; // limpia la fecha facturada para no afectar lecturas manuales
            return "ERROR| Error -> " + ex.getMessage();
        }
        salirse = false;//evita el dowork
        indicadorManual = 0;//evita envios
        MODO = ""; // terminada la liquidacion automatica se vuelve al modo normal (si no, no vuelve a pedir foto)
        FECHAFACTURADA = ""; // limpia la fecha facturada para no afectar lecturas manuales
        procesandoenvioenHilos_CPCAN = 0;
        procesandoenvioenHilos = 0;
        conexionGPRSActiva = 0;
        return "INFO|OK";
    }

    private String IncluirDatosEnModoAutomatico2() {//78000

        int contar = 1;
        int controlliquidacion = 1;
        procesandoenvioenHilos_CPCAN = 1;//evita envios
        procesandoenvioenHilos = 1;//evita envios
        conexionGPRSActiva = 1;//evita envios
        salirse = true;//evita el dowork

        Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 1 punto");

        try {
            File ArchivoResumen = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/RESUMEN_ENVIOSGPRS.TXT");

            if (!ArchivoResumen.exists()) {
                File ArchivoRutaBackup = new File(VariablesGlobales.directorioactual + "/BACKUPLECTURAS" + nombreBackup + ".SDA");

                if (ArchivoRutaBackup.exists()) {
                    utils.CrearCopia(ArchivoRutaBackup.getAbsolutePath(), ArchivoResumen.getAbsolutePath());
                }
            }

            if (ArchivoResumen.exists()) {
                FileReader stream3 = new FileReader(ArchivoResumen);
                BufferedReader reader = new BufferedReader(stream3);
                String linea;

                abrirArchivosDeFacturacion();

                String txt_Lectura_Actual = "";

                Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 2 punto");

                String separador =";";

                while ((linea = reader.readLine()) != null) {
                    indicadorManual = 1;

                    if (linea.contains(";")) {
                        separador = ";";
                    } else if (linea.contains("|")) {
                        separador = "\\|";
                    } else {
                        continue;
                    }

                    if (txt_Lectura_Actual.trim().length() > 0)
                        controlliquidacion = parseStringToInteger(txt_Lectura_Actual.trim());
                    if (contar >= controlliquidacion) {
                        String[] arr = linea.split(separador);

                        PCODIGO = arr[6] + String.format("%1$3s", arr[7]).replace(" ", "0");
                        NROCONTADOR = arr[8];
                        IDCONTADOR = arr[9];
                        LECTURAFACTURADA = arr[10];//11
                        CAUSANOLECTURA = arr[11];//12
                        CONSUMOLIQUIDADO = arr[32];//31
                        FECHAFACTURADA = "";//sin fecha facturada en este formato: la liquidación usa la fecha del equipo

                        CuentaDiferencias = PCODIGO.trim(); //tomar la lectura y enviarla a proceso de liquidar factura

                        if ((!LECTURAFACTURADA.trim().equals("0") && !LECTURAFACTURADA.trim().equals("")) || !(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")) {
                            infoRegistroSalida.BuscarSecuencialSregistrosConConcecutivo(PCODIGO, IDCONTADOR);

                            if (infoRegistroSalida.encontro_TablaRegistroSalida > 0) {
                                VariablesGlobales.registroactual = infoRegistroSalida.encontro_TablaRegistroSalida;//Convert.ToInt32(InfoMedidorEntrada.ECONTADPRIMERREGISTRO);

                                Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 3 punto");
                                leerInformacionUsuario(1);
                                Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 4 punto");
                                visualizarInformacionCliente(0);
                                Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 4 punto");
                                if (infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X"))
                                {
                                    LECTURAFACTURADA="0000000";
                                }

                                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("F") || infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("K"))
                                    continue;
                                //primero si la cadena es mayor a cero se ejecuta

                                if (!LECTURAFACTURADA.trim().equals("0") || !(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")) {
                                    txt_Lectura_Actual = parseStringToInteger(LECTURAFACTURADA.trim()) + "";
                                    variableTomarDatosLectura = false;

                                    limpiarTarifaReactivaSiCambiaCuenta(PCODIGO);
                                    if (validarEstadoRegistro(VariablesGlobales.registroactual, "") == 0) {
                                        if ((String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00") || CAUSANOLECTURA.trim().equals("40")) {
                                            indicadorManual = 1;
                                            procesarLectura(1, 0, txt_Lectura_Actual.trim(), "XY");
                                        } else {
                                            if (!(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")) {
                                                indicadorManual = 1;
                                                if (ingresarAnomaliaNoLectura(0, CAUSANOLECTURA.trim()) == 1) {
                                                    procesarLectura(0, 0, "", CAUSANOLECTURA.trim());
                                                }
                                            }
                                        }
                                    }

                                    variableTomarDatosLectura = false;
                                    txt_Lectura_Actual = "";
                                    cerrarDirectasPendientes(PCODIGO); // directas sin linea de SIEC: lectura 0
                                }
                            }
                        }
                    }
                    ++contar;
                }
                reader.close();
                cerrarArchivosFacturacion();
            } else {
                return "INFO|No Existe el Archivo";
            }
        } catch (Exception ex) {
            Log.e("ERROR", "[MenuDeLiquidacion]IncluirDatosEnModoAutomatico(); " + ex.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]IncluirDatosEnModoAutomatico(); " + ex.getMessage());
            MODO = ""; // tambien si la liquidacion automatica falla
            FECHAFACTURADA = ""; // limpia la fecha facturada para no afectar lecturas manuales
            return "ERROR|Error -> " + ex.getMessage();
        }
        salirse = false;//evita el dowork
        indicadorManual = 0;//evita envios
        MODO = ""; // terminada la liquidacion automatica se vuelve al modo normal (si no, no vuelve a pedir foto)
        FECHAFACTURADA = ""; // limpia la fecha facturada para no afectar lecturas manuales
        procesandoenvioenHilos_CPCAN = 0;
        procesandoenvioenHilos = 0;
        conexionGPRSActiva = 0;
        return "INFO|OK";
    }

    private String IncluirDatosEnModoAutomatico3() {//78000

        int contar = 1;
        int controlliquidacion = 1;
        procesandoenvioenHilos_CPCAN = 1;//evita envios
        procesandoenvioenHilos = 1;//evita envios
        conexionGPRSActiva = 1;//evita envios
        salirse = true;//evita el dowork

        Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 1 punto");

        try {
            File ArchivoResumen = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/RESUMEN_TABLADB.TXT");

            if (!ArchivoResumen.exists()) {
                File ArchivoRutaBackup = new File(VariablesGlobales.directorioactual + "/BACKUPLECTURAS" + nombreBackup + ".SDA");

                if (ArchivoRutaBackup.exists()) {
                    utils.CrearCopia(ArchivoRutaBackup.getAbsolutePath(), ArchivoResumen.getAbsolutePath());
                }
            }

            if (ArchivoResumen.exists()) {
                FileReader stream3 = new FileReader(ArchivoResumen);
                BufferedReader reader = new BufferedReader(stream3);
                String linea;

                abrirArchivosDeFacturacion();

                String txt_Lectura_Actual = "";

                Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 2 punto");
                String separador =";";
                while ((linea = reader.readLine()) != null) {
                    indicadorManual = 1;
                    if (linea.contains(";")) {
                        separador = ";";
                    } else if (linea.contains("|")) {
                        separador = "\\|";
                    } else {
                        continue;
                    }
                    if (txt_Lectura_Actual.trim().length() > 0)
                        controlliquidacion = parseStringToInteger(txt_Lectura_Actual.trim());
                    if (contar >= controlliquidacion) {
                        String[] arr = linea.split(separador);

                        PCODIGO = arr[6] + String.format("%1$3s", arr[7]).replace(" ", "0");
                        NROCONTADOR = arr[8];
                        IDCONTADOR = arr[9];
                        LECTURAFACTURADA = arr[11];//11
                        CAUSANOLECTURA = arr[12];//12
                        CONSUMOLIQUIDADO = arr[31];//31
                        FECHAFACTURADA = "";//sin fecha facturada en este formato: la liquidación usa la fecha del equipo

                        if (LECTURAFACTURADA.trim().equals("") && CAUSANOLECTURA.trim().equals(""))
                        {
                            LECTURAFACTURADA="0000000";
                        }
                        CuentaDiferencias = PCODIGO.trim(); //tomar la lectura y enviarla a proceso de liquidar factura

                        if ((!LECTURAFACTURADA.trim().equals("0") && !LECTURAFACTURADA.trim().equals("")) || !(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")) {
                            infoRegistroSalida.BuscarSecuencialSregistrosConConcecutivo(PCODIGO, IDCONTADOR);

                            if (infoRegistroSalida.encontro_TablaRegistroSalida > 0) {
                                VariablesGlobales.registroactual = infoRegistroSalida.encontro_TablaRegistroSalida;//Convert.ToInt32(InfoMedidorEntrada.ECONTADPRIMERREGISTRO);

                                Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 3 punto");
                                leerInformacionUsuario(1);
                                Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 4 punto");
                                visualizarInformacionCliente(0);
                                Log.e("INFO", "IncluirDatosEnModoAutomatico2| paso 4 punto");
                                if (infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X"))
                                {
                                    LECTURAFACTURADA="0000000";
                                }

                                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("F") || infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("K"))
                                    continue;
                                //primero si la cadena es mayor a cero se ejecuta

                                if (!LECTURAFACTURADA.trim().equals("0") || !(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")) {
                                    txt_Lectura_Actual = parseStringToInteger(LECTURAFACTURADA.trim()) + "";
                                    variableTomarDatosLectura = false;

                                    limpiarTarifaReactivaSiCambiaCuenta(PCODIGO);
                                    if (validarEstadoRegistro(VariablesGlobales.registroactual, "") == 0) {
                                        if ((String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")|| CAUSANOLECTURA.trim().equals("40")) {
                                            indicadorManual = 1;
                                            procesarLectura(1, 0, txt_Lectura_Actual.trim(), "XY");
                                        } else {
                                            if (!(String.format("%1$2s", CAUSANOLECTURA.trim()).replace(" ", "0")).equals("00")) {
                                                indicadorManual = 1;
                                                if (ingresarAnomaliaNoLectura(0, CAUSANOLECTURA.trim()) == 1) {
                                                    procesarLectura(0, 0, "", CAUSANOLECTURA.trim());
                                                }
                                            }
                                        }
                                    }

                                    variableTomarDatosLectura = false;
                                    txt_Lectura_Actual = "";
                                }
                            }
                        }
                    }
                    ++contar;
                }
                reader.close();
                cerrarArchivosFacturacion();
            } else {
                return "INFO|No Existe el Archivo";
            }
        } catch (Exception ex) {
            Log.e("ERROR", "[MenuDeLiquidacion]IncluirDatosEnModoAutomatico(); " + ex.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]IncluirDatosEnModoAutomatico(); " + ex.getMessage());
            MODO = ""; // tambien si la liquidacion automatica falla
            FECHAFACTURADA = ""; // limpia la fecha facturada para no afectar lecturas manuales
            return "ERROR|Error -> " + ex.getMessage();
        }
        salirse = false;//evita el dowork
        indicadorManual = 0;//evita envios
        MODO = ""; // terminada la liquidacion automatica se vuelve al modo normal (si no, no vuelve a pedir foto)
        FECHAFACTURADA = ""; // limpia la fecha facturada para no afectar lecturas manuales
        procesandoenvioenHilos_CPCAN = 0;
        procesandoenvioenHilos = 0;
        conexionGPRSActiva = 0;
        return "INFO|OK";
    }
    // =====================================================================================
    // Liquidación de energía de la cuenta (mensual / bimensual / trimestral)
    //
    //   - Un medidor por cliente: si tiene tarifa reactiva se liquida R y luego A; si no, solo A.
    //   - La periodicidad se toma por cuenta del campo BIMESTRAL: 1 mensual, 2 bimensual, 3 trimestral.
    //   - La reactiva se ejecuta antes que la activa: alimenta subsidiocontribucionreactiva.
    // =====================================================================================

    /**
     * @return 1 si la cuenta se liquidó, -1 si hubo datos inválidos o falló la tarifa.
     *         Con -1 la cuenta no se marca como liquidada (INDFACTURACION no pasa a "K").
     */
    private int ejecutarLiquidacionCuenta() {
        variables.pesosenergia = 0;
        variables.pesosenergiareactiva = 0;
        subsidiocontribucionreactiva = 0;
        valorreferenciareactiva = 0;

        try {
            if (variables.evaluarConServicio(infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim()) == 1) {
                final DatosLiquidacion datos = new DatosLiquidacion(apuntadortarifareactiva > 0);
                final int resultado = liquidarEnergia(datos);
                if (resultado < 0) {
                    escribeResumenTiempo(variableResumenLiquidacion + " Liquidación de energía falló, código " + resultado);
                    return -1; // no se reliquidan conceptos con valores de energía parciales
                }
            }

            variables.pesosenergia = variables.ejecutarAjusteUnidades(variables.pesosenergia);
            variables.pesosenergiareactiva = variables.ejecutarAjusteUnidades(variables.pesosenergiareactiva);

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ejecutarReliquidacionConceptos ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + "  Entra a ejecutarReliquidacionConceptos()");

            guardarDiasFacturados();
            aplicarMetasConsumo();
            ejecutarReliquidacionConceptos(variables.pesosenergia);

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ejecutarReliquidacionConceptos ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + "  FIN a ejecutarReliquidacionConceptos()");
            return 1;
        } catch (DatoInvalidoException e) {
            mensajeT("Datos inválidos para liquidar: " + e.getMessage(), msgMedio);
            registrarError("ejecutarLiquidacionCuenta", e);
            return -1;
        } catch (Exception e) {
            mensajeT("Problemas liquidando la cuenta", msgMedio);
            registrarError("ejecutarLiquidacionCuenta", e);
            return -1;
        }
    }

    /** Un medidor por cliente: si tiene tarifa reactiva, se liquidan R y A; si no, solo A. */
    private int liquidarEnergia(DatosLiquidacion datos) throws DatoInvalidoException {
        if (apuntadortarifareactiva > 0) {
            return liquidarConReactiva(datos);
        }
        return liquidarActiva(datos.consumoFacturado, datos);
    }

    private int liquidarConReactiva(DatosLiquidacion datos) throws DatoInvalidoException {
        if (datos.consumo1 < datos.consumo2 / 2) {
            return liquidarActiva(datos.consumo2, datos);
        }
        // La reactiva va primero: alimenta subsidiocontribucionreactiva, que usa la activa
        final int rReactiva = liquidarReactiva(datos.consumo3, datos);
        if (rReactiva < 0) {
            return rReactiva;
        }
        final int rActiva = liquidarActiva(datos.consumo2, datos);
        return Math.min(rReactiva, rActiva);
    }

    private int liquidarActiva(double consumo, DatosLiquidacion datos) throws DatoInvalidoException {
        if (datos.esMensual()) {
            return liquidarConsumoConTarifas(consumo, datos.valorSubsistencia, datos.valorKwhActiva,
                    datos.anio, datos.mes, datos.tarifaActiva, variables.pesosenergia);
        }
        return liquidarConsumoPorPeriodosConTarifas(aKwEntero(consumo), datos.periodicidad, datos.valorSubsistencia,
                datos.valorKwhActiva, datos.anio, datos.mes, datos.tarifaActiva);
    }

    private int liquidarReactiva(double consumo, DatosLiquidacion datos) throws DatoInvalidoException {
        escribeResumenTiempo(variableResumenLiquidacion + " Hara liquidacion de la reactiva con el consumo " + consumo);
        if (datos.esMensual()) {
            return liquidarConsumoConTarifasReactiva(consumo, datos.valorSubsistencia, datos.valorKwhReactiva,
                    datos.anio, datos.mes, datos.tarifaReactiva, variables.pesosenergia);
        }
        return liquidarConsumoPorPeriodosConTarifasReactiva(aKwEntero(consumo), datos.periodicidad, datos.valorSubsistencia,
                datos.valorKwhReactiva, datos.anio, datos.mes, datos.tarifaReactiva);
    }

    /** Datos de entrada de la cuenta, convertidos y validados una sola vez. */
    private final class DatosLiquidacion {
        final int periodicidad;
        final int valorSubsistencia;
        final double consumoFacturado;
        final double consumo1;
        final double consumo2;
        final double consumo3;
        final double valorKwhActiva;
        final double valorKwhReactiva;
        final String anio;
        final String mes;
        final String tarifaActiva;
        final String tarifaReactiva;

        /** @param conReactiva si la cuenta tiene tarifa reactiva, sus campos se vuelven obligatorios */
        DatosLiquidacion(boolean conReactiva) throws DatoInvalidoException {
            periodicidad = leerEntero(infoClienteEntrada.gettablaEntradaClientes_Bimestral(), "BIMESTRAL", true);
            if (periodicidad < 1 || periodicidad > 3) {
                throw new DatoInvalidoException("BIMESTRAL no soportado: " + periodicidad + " (se espera 1, 2 o 3)");
            }
            // Trunca decimales igual que parseStringToInteger, que es como se leía antes
            valorSubsistencia = (int) leerDecimal(infoRegistroEntrada.gettablaRegistroDeEntrada_VALORSUBSISTENCIA(), "VALORSUBSISTENCIA", true);
            valorKwhActiva    = leerDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR1VLORKWH(), "MDDOR1VLORKWH", true);
            valorKwhReactiva  = leerDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR2VLORKWH(), "MDDOR2VLORKWH", conReactiva);

            consumoFacturado  = leerConsumo(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO(), "CONSUMOFACTURADO", true);
            consumo1          = leerConsumo(infoClienteSalida.gettablaClienteSalida_CONSUMO1(), "CONSUMO1", conReactiva);
            consumo2          = leerConsumo(infoClienteSalida.gettablaClienteSalida_CONSUMO2(), "CONSUMO2", conReactiva);
            consumo3          = leerConsumo(infoClienteSalida.gettablaClienteSalida_CONSUMO3(), "CONSUMO3", conReactiva);

            anio = requerirTexto(infoClienteEntrada.gettablaEntradaClientes_anio(), "ANIO");
            mes  = requerirTexto(infoRegistroEntrada.gettablaRegistroDeEntrada_MES(), "MES");
            tarifaActiva   = String.valueOf(apuntadortarifaactiva);
            tarifaReactiva = String.valueOf(apuntadortarifareactiva);
        }

        boolean esMensual() {
            return periodicidad == 1;
        }
    }

    private static final class DatoInvalidoException extends Exception {
        private static final long serialVersionUID = 1L;

        DatoInvalidoException(String mensaje) {
            super(mensaje);
        }
    }

    private static double leerDecimal(String valor, String campo, boolean requerido) throws DatoInvalidoException {
        final String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            if (requerido) {
                throw new DatoInvalidoException(campo + " vacío");
            }
            return 0d;
        }
        final double numero;
        try {
            numero = Double.parseDouble(limpio.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException(campo + " no numérico: '" + limpio + "'");
        }
        if (Double.isNaN(numero) || Double.isInfinite(numero)) {
            throw new DatoInvalidoException(campo + " fuera de rango: '" + limpio + "'");
        }
        return numero;
    }

    private static double leerConsumo(String valor, String campo, boolean requerido) throws DatoInvalidoException {
        final double consumo = leerDecimal(valor, campo, requerido);
        if (consumo < 0) {
            throw new DatoInvalidoException(campo + " negativo: " + consumo);
        }
        return consumo;
    }

    private static int leerEntero(String valor, String campo, boolean requerido) throws DatoInvalidoException {
        final double numero = leerDecimal(valor, campo, requerido);
        if (numero != Math.rint(numero) || numero > Integer.MAX_VALUE || numero < Integer.MIN_VALUE) {
            throw new DatoInvalidoException(campo + " no es entero: " + numero);
        }
        return (int) numero;
    }

    private static String requerirTexto(String valor, String campo) throws DatoInvalidoException {

        final String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new DatoInvalidoException(campo + " vacío");
        }
        return limpio;
    }

    /** Conserva el comportamiento actual: trunca decimales. Si negocio define redondeo, se cambia solo aquí. */
    private static int aKwEntero(double consumo) throws DatoInvalidoException {
        if (consumo > Integer.MAX_VALUE) {
            throw new DatoInvalidoException("Consumo excede el rango permitido: " + consumo);
        }
        return (int) consumo;
    }

    /**
     * NUCLEO de la busqueda/calculo de tarifa, SIN aplicar el ajuste al peso
     * (variables.ejecutarAjusteUnidades) todavia. Deja los valores RAW (con
     * decimales) en 'resultado', para que el llamador decida CUANDO redondear:
     *   - liquidarConsumoConTarifas (mensual) redondea de inmediato, porque
     *     solo hay un valor.
     *   - liquidarConsumoPorPeriodosConTarifas(Reactiva) ACUMULA los valores RAW
     *     de cada periodo y ajusta el subsidio una sola vez al final.
     *
     * IMPORTANTE: asume que la tabla de tarifas YA esta abierta (no abre ni
     * cierra el archivo) -- eso es responsabilidad de quien llama, para poder
     * abrir una sola vez en la liquidacion por periodos.
     *
     * @param resultado arreglo de salida, tamano 2:
     *                    resultado[0] = valor de consumo RAW (sin redondear)
     *                    resultado[1] = subsidio/contribucion RAW (sin redondear)
     * @return 1 si encontro el consumo en la tabla; 0 si tuvo que usar el
     *         fallback (no encontrado)
     */

    private int calcularValorTarifaRaw(double consumo, double consumoSubsistencia, double valorReferenciaPorKwh,
                                       String anio, String mes, String codtarifa,
                                       double[] resultado, String Tipo) {
        resultado[0] = 0;
        resultado[1] = 0;

        if (consumoSubsistencia < 0) consumoSubsistencia = 0;

        //se encontro que los trimestrales de consumos superiores de la subsistencia estan analizados mal porque el consumo representa tres meses y el lo tomaba como un solo periodo de ahi que toca mirar  si haciendo el movimiento indicado queda bien
        //y es al recibir el consumo de subsitencia dividirlo en lor periodos
        consumoSubsistencia = consumoSubsistencia/parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim());

        long consumoParaTabla;
        long consumoExcedente;
        if (consumo > consumoSubsistencia) {
            consumoParaTabla = Math.round(consumoSubsistencia);
            consumoExcedente = Math.round(consumo - consumoSubsistencia);
        } else {
            consumoParaTabla = Math.round(consumo);
            consumoExcedente = 0;
        }

        if (infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION().trim().equals("")) {
            infoClienteEntrada.settablaEntradaClientes_MDDOR1SBSDIOCNTRBCION("0");
            infoClienteEntrada.settablaEntradaClientes_MDDOR2SBSDIOCNTRBCION("0");
        }

        if (consumoSubsistencia == 0) {
            double valorConsumoRaw = valorReferenciaPorKwh * consumo;
            double subsidioRaw =0;
            if (Tipo.equals("A"))
                subsidioRaw = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION()) * valorConsumoRaw / 100;
            else
                subsidioRaw = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR2SBSDIOCNTRBCION()) * valorConsumoRaw / 100;
            resultado[0] = valorConsumoRaw;
            resultado[1] = subsidioRaw;
            return 1;
        }

        String idBuscar = construirIdTarifa(anio, mes, codtarifa, consumoParaTabla);
        tablaTarifa.buscarbinario_TablaTarifas(idBuscar);

        if (tablaTarifa.encontro_TablaTarifas == 0) {
            Log.e("liquidacion", "No se encontro el consumo en TablaTarifas: " + idBuscar);

            double valorConsumoRaw = valorReferenciaPorKwh * consumo;

            String idMaximo = construirIdTarifa(anio, mes, codtarifa, 99999999);
            tablaTarifa.buscarbinario_TablaTarifas(idMaximo);

            double subsidioRaw;
            //nuevo antes de ir a constatar en las tarifas
            if (tablaTarifa.encontro_TablaTarifas > 0) {
                double diferencia = parsearDecimal(tablaTarifa.gettablaTarifas_VLORKWH().trim())
                        - parsearDecimal(tablaTarifa.gettablaTarifas_VLORRKWH().trim());
                subsidioRaw = consumo * diferencia;
            } else {
                if (Tipo.equals("A"))
                    subsidioRaw = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION())
                            * consumo * valorReferenciaPorKwh / 100;
                else
                    subsidioRaw = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR2SBSDIOCNTRBCION())
                            * consumo * valorReferenciaPorKwh / 100;
            }

            if (consumoParaTabla > 0 && subsidioRaw == 0 && consumoSubsistencia>0) {
                if (Tipo.equals("A"))
                {
                    subsidioRaw = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION())
                            * consumoParaTabla * valorReferenciaPorKwh / 100;
                }
                else

                {
                    subsidioRaw = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR2SBSDIOCNTRBCION())
                            * consumoParaTabla * valorReferenciaPorKwh / 100;
                }
            }

            resultado[0] = valorConsumoRaw;
            resultado[1] = subsidioRaw;
            return 0;
        }

        double valorNominal = parsearDecimal(tablaTarifa.gettablaTarifas_VLORKWH().trim());
        double valorReal = parsearDecimal(tablaTarifa.gettablaTarifas_VLORRKWH().trim());

        double subsidioRaw = valorNominal - valorReal;
        double valorConsumoRaw = valorReal + (valorReferenciaPorKwh * consumoExcedente);

        resultado[0] = valorConsumoRaw;
        resultado[1] = subsidioRaw;
        return 1;
    }
    /**
     * Liquidacion MENSUAL (la que ya tenias funcionando) -- ahora implementada
     * sobre calcularValorTarifaRaw, aplicando el ajuste al peso UNA vez, igual
     * que antes. El comportamiento externo no cambia para quien ya la usa.
     */
    /**
     * Activa en 0 con reactiva cobrada: la contribucion/subsidio de la reactiva (subsidiocontribucionreactiva) se
     * guarda en CONTRIBUCIONENERGIA junto con la de la activa, pero la activa sale antes de escribirla cuando su
     * consumo es 0. Aqui se escribe sola para que no se pierda (ej. 981092071: comercial, activa 0, reactiva
     * 26 kWh, contribucion 20 % = $1.471).
     */
    private void guardarContribucionSoloReactiva() {
        if (subsidiocontribucionreactiva != 0) {
            infoClienteSalida.settablaClienteSalida_CONTRIBUCIONENERGIA(
                    Integer.toString((int) variables.ejecutarAjusteUnidades(subsidiocontribucionreactiva)));
        }
    }

    private int liquidarConsumoConTarifas(double consumo, double consumoSubsistencia, double valorReferenciaPorKwh,
                                          String anio, String mes, String codtarifa,
                                          double resultadoNoUsado) {
        Pesos_energia_trimestra = 0;
        variables.pesosenergia = 0;
        int abriotarifas = 0;

        try {
            if (consumo==0) {
                guardarContribucionSoloReactiva();
                return 1;
            }

            if (tablaTarifa.abrir_TablaTarifas(tablaTarifa.getArchivo_TablaTarifas())) {
                abriotarifas = 1;

                double[] raw = new double[2];
                int r = calcularValorTarifaRaw(consumo, consumoSubsistencia, valorReferenciaPorKwh,
                        anio, mes, codtarifa, raw,"A");

                variables.pesosenergia = variables.ejecutarAjusteUnidades(raw[0]);
                infoClienteSalida.settablaClienteSalida_CONTRIBUCIONENERGIA(
                        Integer.toString((int) variables.ejecutarAjusteUnidades(raw[1] + subsidiocontribucionreactiva)));

                tablaTarifa.Cerrar_TablaTarifas();
                return r;
            } else {
                mensajeT("No se puede abrir tabla de tarifas", msgMedio);
                return -1;
            }
        } catch (Exception e) {
            mensajeT("Problemas procesando Tabla Tarifas", msgMedio);
            String[] time = getTimeError().split("\\|");
            utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|" + Ciclo.substring(0, 3) + "|" +
                    infoClienteEntrada.gettablaEntradaClientes_mes() + "|" + infoClienteEntrada.gettablaEntradaClientes_anio() + "|" +
                    serialPDA + "|" + "[MenuDeLiquidacion]liquidarConsumoConTarifas()|" + e.getMessage() + "|" + time[0] + "|" + time[1] + "|");
            if (abriotarifas == 1) {
                tablaTarifa.Cerrar_TablaTarifas();
            }
            return -1;
        }

    //    return 1;
    }

    /**
     * Liquidacion TRIMESTRAL sobre calcularValorTarifaRaw: abre la tabla de
     * tarifas UNA sola vez, hace las 3 busquedas mensuales, ACUMULA los 3
     * valores sin redondear, y aplica el ajuste al peso UNA sola vez sobre el
     * total -- para no perder 1-2 pesos redondeando 3 veces por separado.
     *
     * @param consumoTotal          consumo TOTAL del trimestre (entero, kWh)
     * @param consumoSubsistencia   limite de subsistencia MENSUAL (igual para los 3 meses)
     * @param valorReferenciaPorKwh tarifa de referencia por kWh (igual para los 3 meses)
     * @param anios                 arreglo de 3: ano de cada uno de los 3 meses del trimestre
     * @param meses                 arreglo de 3: mes de cada uno de los 3 meses del trimestre
     * @param codtarifa             codigo de tarifa del cliente
     * @return 1 si los 3 meses encontraron tarifa en tabla; 0 si alguno uso
     *         fallback; -1 si hubo una excepcion real
     */

    private int liquidarConsumoPorPeriodosConTarifas(int consumoTotal, int numeroPeriodos,
                                                     double consumoSubsistencia, double valorReferenciaPorKwh,
                                                     String anios, String meses, String codtarifa) {
        PesosEnergiaConvenio = 0;
        PesosEnergiaContrConvenio = 0;

        if (consumoTotal == 0) {
            guardarContribucionSoloReactiva();
            return 1;
        }
        if (numeroPeriodos != 2 && numeroPeriodos != 3) {
            mensajeT("Periodicidad no soportada: " + numeroPeriodos, msgMedio);
            return -1;
        }
        if (!tablaTarifa.abrir_TablaTarifas(tablaTarifa.getArchivo_TablaTarifas())) {
            mensajeT("No se puede abrir tabla de tarifas", msgMedio);
            return -1;
        }

        try {
            // Nunca más convenios que kW: con consumo 1 solo el primer periodo lleva convenio
            final int numeroConvenios = Math.min(contarConvenios(), consumoTotal);
            final int[] consumoPorPeriodo = repartirConsumoPorPeriodos(consumoTotal, numeroPeriodos);
            final double[] raw = new double[2];

            double totalRawValor = 0;
            double totalRawSubsidio = 0;
            int peorResultado = 1;

            for (int i = 0; i < numeroPeriodos; i++) {
                Arrays.fill(raw, 0d); // un periodo en 0 nunca hereda el valor del anterior

                if (consumoPorPeriodo[i] > 0) {
                    int r = calcularValorTarifaRaw(consumoPorPeriodo[i], consumoSubsistencia, valorReferenciaPorKwh,
                            anios, meses, codtarifa, raw, "A");
                    peorResultado = Math.min(peorResultado, r);

                    totalRawValor += variables.ejecutarAjusteUnidades(raw[0]);
                    totalRawSubsidio += raw[1]; // el subsidio se ajusta al final, no por periodo
                }

                if (i < numeroConvenios) {
                    PesosEnergiaConvenio = totalRawValor;
                    PesosEnergiaContrConvenio = totalRawSubsidio;
                }
            }

            PesosEnergiaContrConvenio = variables.ejecutarAjusteUnidades(PesosEnergiaContrConvenio);
            variables.pesosenergia = variables.ejecutarAjusteUnidades(totalRawValor);
            infoClienteSalida.settablaClienteSalida_CONTRIBUCIONENERGIA(
                    Integer.toString((int) variables.ejecutarAjusteUnidades(totalRawSubsidio + subsidiocontribucionreactiva)));

            return peorResultado;
        } catch (Exception e) {
            mensajeT("Problemas procesando Tabla Tarifas", msgMedio);
            registrarError("liquidarConsumoPorPeriodosConTarifas", e);
            return -1;
        } finally {
            tablaTarifa.Cerrar_TablaTarifas();
        }
    }

    /**
     * Reparte el consumo en partes enteras, descendente: el residuo va a los primeros periodos.
     * 3 periodos: 1->[1,0,0], 2->[1,1,0], 5->[2,2,1], 91->[31,30,30], 92->[31,31,30]
     * 2 periodos: 1->[1,0], 5->[3,2]
     */
    private int[] repartirConsumoPorPeriodos(int consumoTotal, int numeroPeriodos) {
        if (consumoTotal < 0) {
            throw new IllegalArgumentException("Consumo negativo: " + consumoTotal);
        }
        if (numeroPeriodos <= 0) {
            throw new IllegalArgumentException("Número de periodos inválido: " + numeroPeriodos);
        }

        final int base = consumoTotal / numeroPeriodos;
        final int residuo = consumoTotal % numeroPeriodos;
        final int[] consumoPorPeriodo = new int[numeroPeriodos];

        for (int i = 0; i < numeroPeriodos; i++) {
            consumoPorPeriodo[i] = base + (i < residuo ? 1 : 0);
        }
        return consumoPorPeriodo;
    }
    private int contarConvenios() {
        int total = 0;
        if (!infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1CNCPTO().trim().isEmpty()) total++;
        if (!infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2CNCPTO().trim().isEmpty()) total++;
        if (!infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3CNCPTO().trim().isEmpty()) total++;
        return total;
    }
    private void registrarError(String metodo, Exception e) {
        try {
            String[] time = getTimeError().split("\\|");
            utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|" + Ciclo.substring(0, 3) + "|"
                    + infoClienteEntrada.gettablaEntradaClientes_mes() + "|" + infoClienteEntrada.gettablaEntradaClientes_anio() + "|"
                    + serialPDA + "|[MenuDeLiquidacion]" + metodo + "()|" + e + "|" + time[0] + "|" + time[1] + "|");
        } catch (Exception ignored) {
            // el log nunca debe tumbar la liquidación
        }
    }
  private int liquidarConsumoPorPeriodosConTarifasReactiva(int consumoTotal, int numeroPeriodos,
                                                           double consumoSubsistencia, double valorReferenciaPorKwh,
                                                           String anios, String meses, String codtarifa) {
      PesosEnergiaReactConvenio = 0;
      PesosEnergiaReactContrConvenio = 0;
      // Se reinician siempre: la activa usa subsidiocontribucionreactiva y no debe heredar el valor de la cuenta anterior
      variables.pesosenergiareactiva = 0;
      subsidiocontribucionreactiva = 0;

      if (consumoTotal == 0) {
          return 1;
      }
      if (numeroPeriodos != 2 && numeroPeriodos != 3) {
          mensajeT("Periodicidad no soportada: " + numeroPeriodos, msgMedio);
          return -1;
      }
      if (!tablaTarifa.abrir_TablaTarifas(tablaTarifa.getArchivo_TablaTarifas())) {
          mensajeT("No se puede abrir tabla de tarifas", msgMedio);
          return -1;
      }

      try {
          // Regla original de la reactiva: con consumo menor a 3 solo aplica 1 convenio
          int numeroConvenios = contarConvenios();
          if (numeroConvenios > 1 && consumoTotal < 3) {
              numeroConvenios = 1;
          }

          final int[] consumoPorPeriodo = repartirConsumoPorPeriodos(consumoTotal, numeroPeriodos);
          final double[] raw = new double[2];

          double totalRawValor = 0;
          double totalRawSubsidio = 0;
          int peorResultado = 1;

          for (int i = 0; i < numeroPeriodos; i++) {
              Arrays.fill(raw, 0d); // un periodo en 0 nunca hereda el valor del anterior

              if (consumoPorPeriodo[i] > 0) {
                  int r = calcularValorTarifaRaw(consumoPorPeriodo[i], consumoSubsistencia, valorReferenciaPorKwh,
                          anios, meses, codtarifa, raw, "R");
                  peorResultado = Math.min(peorResultado, r);

                  totalRawValor += variables.ejecutarAjusteUnidades(raw[0]);
                  totalRawSubsidio += raw[1]; // el subsidio se ajusta al final, no por periodo
              }

              if (i < numeroConvenios) {
                  PesosEnergiaReactConvenio = totalRawValor;
                  PesosEnergiaReactContrConvenio = totalRawSubsidio;
              }
          }

          PesosEnergiaReactContrConvenio = variables.ejecutarAjusteUnidades(PesosEnergiaReactContrConvenio);
          variables.pesosenergiareactiva = variables.ejecutarAjusteUnidades(totalRawValor);
          subsidiocontribucionreactiva = variables.ejecutarAjusteUnidades(totalRawSubsidio);

          return peorResultado;
      } catch (Exception e) {
          mensajeT("Problemas procesando Tabla Tarifas", msgMedio);
          registrarError("liquidarConsumoPorPeriodosConTarifasReactiva", e);
          return -1;
      } finally {
          tablaTarifa.Cerrar_TablaTarifas();
      }
  }

    /**
     * Liquida el consumo de energia contra la nueva estructura de TablaTarifas
     * (id = ANO+MES+CODTARIFA+KWH; VLORKWH = valor pleno de referencia,
     * VLORRKWH = valor real con subsidio/contribucion ya aplicado por EBSA).
     *
     * UNA SOLA busqueda en la tabla: se busca (consumo - consumoExtra), es decir
     * el consumo real o el tope de subsistencia, lo que corresponda. El
     * consumoExtra (lo que pasa de la subsistencia) NO se busca en la tabla:
     * se liquida multiplicandolo directo por 'valorReferenciaPorKwh', que ya
     * viene calculado por el llamador.
     *
     * Ejemplo (el que diste): consumo=200, subsistencia=130 => consumoExtra=70.
     *   1) busca en tabla con 130 -> trae VLORKWH y VLORRKWH de esa fila.
     *   2) valorConsumoTotal = VLORKWH(130) + (70 * valorReferenciaPorKwh)
     *   3) subsidioContribucion = VLORRKWH(130) - VLORKWH(130)  [solo de esa fila]
     *
     * Reemplaza el nucleo de busqueda por tramos de la vieja ejecutarLiquidacionMes
     * (aquella logica de consumosporrangos/valoresporrangos ya no aplica).
     *
     * NOTA: esto NO reemplaza las reglas especiales de clase de servicio "IQ"
     * (division entre familias) ni "EM" (empleados, tope 280 kWh) que ya tenias
     * en ejecutarLiquidacionMes -- esas siguen siendo responsabilidad del
     * llamador.
     *
     * PARAMETROS QUE ME ENVIAS:
     * @param consumo               KWHCLIENTE -- consumo real total del cliente en el periodo (kWh)
     * @param consumoExtra          la parte de 'consumo' que ya calculaste como excedente
     *                              sobre la subsistencia; 0 si el cliente no la supera
     * @param valorReferenciaPorKwh la tarifa de referencia por kWh para liquidar el
     *                              excedente, YA CALCULADA por ti (no la busco yo)
     * @param anio                  ano del periodo a liquidar (necesario para armar el id)
     * @param mes                   mes del periodo a liquidar (necesario para armar el id)
     * @param codtarifa             codigo de tarifa del cliente
     * @param resultado             arreglo de salida, tamano 2 (esto no me lo envias, lo lleno yo):
     *                                resultado[0] = valor total de consumo liquidado
     *                                resultado[1] = valor de subsidio/contribucion
     *                                (positivo = subsidio a favor del cliente,
     *                                 negativo = contribucion a cargo del cliente)
     * @return 1 si liquido correctamente; 0 si no encontro el consumo buscado
     *         en la tabla (revisar LOGEVENTOS.LOG)
     */

    private int liquidarConsumoConTarifasReactiva(double consumo, double consumoSubsistencia, double valorReferenciaPorKwh,
                                          String anio, String mes, String codtarifa,
                                          double resultado) {
        variables.pesosenergiareactiva = 0;
        subsidiocontribucionreactiva =0;
        Pesos_energia_trimestra = 0;

        int abriotarifas=0;

        try {
            if (tablaTarifa.abrir_TablaTarifas(tablaTarifa.getArchivo_TablaTarifas())) {
                abriotarifas=1;

                if (consumoSubsistencia < 0)
                    consumoSubsistencia = 0;
                long consumoParaTabla;
                long consumoExcedente;
                if (consumo > consumoSubsistencia) {
                    consumoParaTabla = Math.round(consumoSubsistencia);
                    consumoExcedente = Math.round(consumo - consumoSubsistencia);
                } else {
                    consumoParaTabla = Math.round(consumo);
                    consumoExcedente = 0;
                }

                if (consumoSubsistencia==0)
                {
                    if (infoClienteEntrada.gettablaEntradaClientes_MDDOR2SBSDIOCNTRBCION().trim().equals("")) {
                        infoClienteEntrada.settablaEntradaClientes_MDDOR2SBSDIOCNTRBCION("0");
                    }
                    variables.pesosenergiareactiva = variables.ejecutarAjusteUnidades(valorReferenciaPorKwh * consumo);
                    subsidiocontribucionreactiva = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR2SBSDIOCNTRBCION()) * variables.pesosenergiareactiva/100;

                    tablaTarifa.Cerrar_TablaTarifas();
                    return 1;
                }

                String idBuscar = construirIdTarifa(anio, mes, codtarifa, consumoParaTabla);
                tablaTarifa.buscarbinario_TablaTarifas(idBuscar);

                if (tablaTarifa.encontro_TablaTarifas == 0) {
                    Log.e("liquidacion", "No se encontro el consumo en TablaTarifas: " + idBuscar);
                    if (infoClienteEntrada.gettablaEntradaClientes_MDDOR2SBSDIOCNTRBCION().trim().equals("")) {
                        infoClienteEntrada.settablaEntradaClientes_MDDOR2SBSDIOCNTRBCION("0");
                    }
                    // Fallback: si no aparece en la tabla, se liquida todo el consumo
                    // real a la tarifa de referencia, para no dejar al cliente en $0.
                    variables.pesosenergiareactiva = variables.ejecutarAjusteUnidades(valorReferenciaPorKwh * consumo);

                    //EL VALOR REAL DE LIQUIDACION DEL SUBSIDIO SON LAS QUE VIENEN EN LA TABLA AQUI PERO CREO QUE LAS DEMAS SON LAS QUE CONTRIBUYEN Y ESAS SE DEBEN DE BUSCAR O NO TOMAR LA
                    idBuscar = construirIdTarifa(anio, mes, codtarifa, 99999999);
                    tablaTarifa.buscarbinario_TablaTarifas(idBuscar);

                    if (tablaTarifa.encontro_TablaTarifas > 0) {
                        //aqui ceria restando una de la otra sacaria la diferencia y de ahi multiplicar para el la contribucion o la otra es multiplicar por el valor real
                        double diferencia = parsearDecimal(tablaTarifa.gettablaTarifas_VLORKWH().trim())-parsearDecimal(tablaTarifa.gettablaTarifas_VLORRKWH().trim());
                        subsidiocontribucionreactiva = consumo * diferencia;
                    }
                    else
                    {
                        subsidiocontribucionreactiva = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR2SBSDIOCNTRBCION()) * consumo * valorReferenciaPorKwh/100;
                    }
                    tablaTarifa.Cerrar_TablaTarifas();
                    return 1;
                }
                escribeResumenTiempo(variableResumenLiquidacion +" Hara liquidacion de la reactiva con el consumo " + tablaTarifa.gettablaTarifas_VLORKWH().trim());
                double valorNominal = parsearDecimal(tablaTarifa.gettablaTarifas_VLORKWH().trim());
                double valorReal = parsearDecimal(tablaTarifa.gettablaTarifas_VLORRKWH().trim());
                subsidiocontribucionreactiva = variables.ejecutarAjusteUnidades(valorNominal - valorReal);
                double valorConsumoTotal = valorReal + (valorReferenciaPorKwh * consumoExcedente);
                variables.pesosenergiareactiva = variables.ejecutarAjusteUnidades(valorConsumoTotal);//resultado[0]

                tablaTarifa.Cerrar_TablaTarifas();
            } else {
                mensajeT("No se puede abrir tabla de tarifas", msgMedio);
                return -1;
            }
        } catch (Exception e) {
            mensajeT("Problemas procesando Tabla Tarifas", msgMedio);
            String[] time = getTimeError().split("\\|");
            utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|" + Ciclo.substring(0, 3) + "|" + infoClienteEntrada.gettablaEntradaClientes_mes() + "|" + infoClienteEntrada.gettablaEntradaClientes_anio() + "|" +
                    serialPDA + "|" + "[MenuDeLiquidacion]AbrirLeeryCerrarTarifas()|" + e.getMessage() + "|" + time[0] + "|" + time[1] + "|");
            if (abriotarifas==1)
            {    tablaTarifa.Cerrar_TablaTarifas();}

            return -1;
        }

        return 1;
    }

    /**
     * Convierte a double un valor que puede venir como texto con coma decimal
     * (ej. "130,5", igual que maneja comaPunto() en TablaTarifas). Usalo si
     * 'consumo' o 'consumoExtra' te llegan como String desde otra tabla, ANTES
     * de pasarlos a liquidarConsumoConTarifas.
     *
     * Ejemplo: double consumo = parsearDecimal(infoRegistro.getConsumoTexto());
     */
    private double parsearDecimal(String valor) {
        if (valor == null || valor.trim().isEmpty()) return 0;
        return Double.parseDouble(valor.trim().replace(",", "."));
    }
    /**
     * Arma el id compuesto (ANO+MES+CODTARIFA+KWH, 17 caracteres) que usa
     * buscarbinario_TablaTarifas, con ceros a la izquierda en cada segmento.
     */
    private String construirIdTarifa(String anio, String mes, String codtarifa, long kwh) {
        int anioNum = Integer.parseInt(anio.trim());
        int mesNum = Integer.parseInt(mes.trim());
        int codNum = Integer.parseInt(codtarifa.trim());
        return String.format("%04d%02d%03d%08d", anioNum, mesNum, codNum, kwh);
    }

    double acobrarAseo = 0;
    /**
     * Metas de consumo (ahorro y exceso), modelo del Caqueta: deja en CLIENTE.SDA los kWh de ahorro, los kWh
     * de exceso y el valor del exceso, que ejecutarReliquidacionConceptos cobra en MetasConsumo.CONCEPTO_EXCESO.
     * Siempre los reinicia: una cuenta que se vuelve a liquidar no arrastra el calculo anterior.
     */
    /** Ahorrar Paga: dias reales entre lecturas de la ultima cuenta liquidada, para el JSON y la respuesta
     *  a EBSA (DIAS_CICLO; -1 si la cuenta no es Ahorrar Paga). La meta puede usar 30, esto no. */
    private int diasCicloAhorrarPaga = -1;

    /** Dias desde la lectura anterior (dd/MM/yyyy del medidor) hasta hoy; 0 si la fecha no sirve. */
    /**
     * Dias del ciclo para Ahorrar Paga: dias de calendario (sin la hora) desde la fecha de la lectura anterior
     * hasta la FECHA_FACTURADA en la liquidacion automatica, o hasta hoy en la lectura manual. Igual que
     * EvaluadorDesviacion. 0 si la fecha anterior no es valida (vacia o en ceros).
     */
    private int diasDesdeLecturaAnterior() {
        try {
            Date anterior = EvaluadorDesviacion.parsearFecha(infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior());
            if (anterior == null) return 0;
            Date actual = EvaluadorDesviacion.parsearFecha(FECHAFACTURADA);
            long dias = EvaluadorDesviacion.diasEntreFechas(anterior, actual != null ? actual : FechaTrabajo.hoy());
            return dias > 0 && dias < 400 ? (int) dias : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Dias facturados de la cuenta: los mismos dias reales que usa Ahorrar Paga (de la fecha de la lectura
     * anterior a la FECHA_FACTURADA en la automatica, o a hoy en la manual). Quedan en CLIENTE.SDA y de ahi
     * pasan a cada linea de ENVIOSGPRS y al JSON. En blanco si la fecha anterior no sirve (0). Solo informa:
     * la liquidacion no los usa.
     */
    private void guardarDiasFacturados() {
        int dias = diasDesdeLecturaAnterior();
        infoClienteSalida.settablaClienteSalida_DiasFacturados(dias > 0 ? String.valueOf(dias) : "");
        escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";dias facturados " + (dias > 0 ? dias : "sin fecha anterior"));
    }

    private void aplicarMetasConsumo() {
        MetasConsumo m = MetasConsumo.NINGUNA;
        String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        diasCicloAhorrarPaga = -1;
        if (MetasConsumo.esAhorrarPaga(infoClienteEntrada.getTablaEntradaClientes_APLICAMETA())) {
            // Ahorrar Paga (EBSA, concepto 530): formula de EBSA, ver MetasConsumo.calcularAhorrarPaga.
            int diasCiclo = diasDesdeLecturaAnterior();
            diasCicloAhorrarPaga = diasCiclo;
            try {
                int hoy = Integer.parseInt(new SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(FechaTrabajo.hoy()));
                // Solo la activa: CONSUMOFACTURADO suma la reactiva que se cobra, y con un giro de la reactiva el excedente
                // salia de 98.000 kWh. En ap_cobro_sitio_ajuste el CONSUMO_REAL de SIEC es el de la activa (404330380:
                // activa 255, reactiva 279, SIEC 255). Ojo: en la tabla de salida la activa es CONSUMO2 y la reactiva
                // CONSUMO1 (al ENVIOSGPRS van cruzados: Consumo1 = CONSUMO2).
                m = MetasConsumo.calcularAhorrarPaga(
                        MetasConsumo.numero(infoClienteSalida.gettablaClienteSalida_CONSUMO2()),
                        infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA(),
                        infoClienteEntrada.getTablaEntradaClientes_METADIARIA(),
                        infoClienteEntrada.getTablaEntradaClientes_FACTORMETA(),
                        infoClienteEntrada.getTablaEntradaClientes_CRO_META(),
                        infoClienteEntrada.getTablaEntradaClientes_META30(),
                        infoClienteEntrada.getTablaEntradaClientes_METAMES(),
                        diasCiclo, hoy);
            } catch (Exception e) {
                utils.Log(logfile, "[MenuDeLiquidacion]aplicarMetasConsumo Ahorrar Paga: " + e.getMessage());
            }
            infoClienteSalida.settablaClienteSalida_ConsumoAhorro("0");
            infoClienteSalida.settablaClienteSalida_ConsumoExcedente("" + m.excedenteKwh);
            infoClienteSalida.settablaClienteSalida_ValorConsumoAdicional("" + m.valorAdicional);
            if (m.diasMeta >= 0) {
                escribeResumenTiempo(cuenta + ";ahorrar paga; dias " + m.diasCiclo + " (meta con " + m.diasMeta + "), meta " + m.metaKwh
                        + " kWh, limite " + m.limiteKwh + " kWh, excedente " + m.excedenteKwh + " kWh, cobro "
                        + m.valorAdicional + (m.pedagogico ? " (pedagogico, no se cobra)" : ""));
            }
            return;
        }
        try {
            // Posibles errores de datos: solo se avisan en el log, el calculo sigue igual que en el Caqueta.
            for (String aviso : MetasConsumo.revisar(
                    infoClienteEntrada.getTablaEntradaClientes_APLICAMETA(),
                    infoClienteEntrada.getTablaEntradaClientes_METAMES(),
                    infoClienteEntrada.getTablaEntradaClientes_METAMES90(),
                    infoClienteEntrada.getTablaEntradaClientes_METAMES110(),
                    infoClienteEntrada.getTablaEntradaClientes_META30(),
                    infoClienteEntrada.getTablaEntradaClientes_FACTORMETA(),
                    infoClienteEntrada.getTablaEntradaClientes_CRO_META())) {
                utils.Log(logfile, "[MenuDeLiquidacion]metas de consumo, cuenta " + cuenta + ": " + aviso);
            }
            // El CU es con el que se liquida la energia (en el Caqueta VALORUNIDADREFERENCIA; en EBSA MDDOR1VLORKWH).
            m = MetasConsumo.calcular(
                    infoClienteEntrada.getTablaEntradaClientes_APLICAMETA(),
                    MetasConsumo.numero(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO()),
                    infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA(),
                    infoClienteEntrada.getTablaEntradaClientes_METAMES(),
                    infoClienteEntrada.getTablaEntradaClientes_METAMES90(),
                    infoClienteEntrada.getTablaEntradaClientes_METAMES110(),
                    infoClienteEntrada.getTablaEntradaClientes_META30(),
                    infoClienteEntrada.getTablaEntradaClientes_FACTORMETA(),
                    infoClienteEntrada.getTablaEntradaClientes_CRO_META(),
                    MetasConsumo.numero(infoClienteEntrada.gettablaEntradaClientes_MDDOR1VLORKWH()));
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]aplicarMetasConsumo: " + e.getMessage());
        }
        infoClienteSalida.settablaClienteSalida_ConsumoAhorro("" + m.ahorroKwh);
        infoClienteSalida.settablaClienteSalida_ConsumoExcedente("" + m.excedenteKwh);
        infoClienteSalida.settablaClienteSalida_ValorConsumoAdicional("" + m.valorAdicional);
        if (m.hayAlgo()) {
            escribeResumenTiempo(cuenta + ";metas de consumo; ahorro "
                    + m.ahorroKwh + " kWh, exceso " + m.excedenteKwh + " kWh, valor " + m.valorAdicional);
        }
    }

    private int ejecutarReliquidacionConceptos(double pesosenergia) {
        double valorconcepto, pesosajuste;
        char[] actividad;
        int conceptoactual;
        int nroconceptos;
        int escriba;
        int tienenI = 0;
        double valor21 = 0;
        double valor51 = 0;
        //nuevas
        double valor55 = 0;
        double valor110 = 0;
        double valor505 = 0;
        double valor710 = 0;
        double CostoDistribucion = 0;
        double SumatoriaDifADeuda = 0;
        int liquidounafinanciacion = 0;

        double acobrar = 0;

        acobrarAseo = 0;

        double acobrarsindeuda = 0;
        variables.pesosenergia = pesosenergia;
        int codconcepto;

        int SeidentificaDeuda = 0;//nuevo

        conceptoactual = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_primercobro().trim());
        nroconceptos = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_nrocobros().trim());
        variables.cuentamalajustada = 0;
        infoCobrosLiquidados.abrir_TablaCobrosRealizados(infoCobrosLiquidados.getArchivo_TablaCobrosRealizados());

        while (nroconceptos > 0) {
            infoCobrosLiquidados.lectura_TablaCobrosRealizados(conceptoactual);

            //nuevo
            if (infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim().contains("-")) {
                infoCobrosLiquidados.settablaCobrosRealizados_Valor(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim().replace("-", ""));
            }

            if (!infoCobrosLiquidados.gettablaCobrosRealizados_NROCUENTACLIENTE().equals(infoClienteEntrada.gettablaEntradaClientes_Cuenta())) {
                mensajeT("Problemas de Archivo de Entrada:\n" + "Los Conceptos de Cobro\n" + "no son de cliente\n" + "que se esta Facturando\n" + infoCobrosLiquidados.gettablaCobrosRealizados_NROCUENTACLIENTE() + "-" + infoClienteEntrada.gettablaEntradaClientes_Cuenta(), msgLargo);
            }

            if (infoCobrosLiquidados.gettablaCobrosRealizados_SALDOPENDIENTE().trim().length() == 0
                    || infoCobrosLiquidados.gettablaCobrosRealizados_SALDOPENDIENTE().trim().equals(".00"))
                infoCobrosLiquidados.settablaCobrosRealizados_saldopendiente("0,00");
            if (infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim().length() == 0
                    || infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim().equals(".00"))
                infoCobrosLiquidados.settablaCobrosRealizados_Valor("0");

            if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().equals("F"))
                valorconcepto = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
            else
                valorconcepto = parseStringToDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());

            if (infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().equals("X")) //nuevo
                SeidentificaDeuda = 1;//nuevo

            valorconcepto = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());

            actividad = infoCobrosLiquidados.gettablaCobrosRealizados_INDICADORACTIVIDAD().toCharArray();
            escriba = 1;

            if (infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim().equals(""))
                infoCobrosLiquidados.settablaCobrosRealizados_Conceptodecobro("0");

            codconcepto = parseStringToInteger(infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim());

            switch (codconcepto) {
                case 21:
                    valorconcepto = variables.pesosenergia;
                    valor_energia = variables.pesosenergia + "";
                    valor21 += valorconcepto;
                    break;

                case MetasConsumo.CONCEPTO_AHORRAR_PAGA:
                    // Ahorrar Paga (530): lo calcula aplicarMetasConsumo; en pedagogico el valor llega en 0.
                    if (!MetasConsumo.esAhorrarPaga(infoClienteEntrada.getTablaEntradaClientes_APLICAMETA())) {
                        break; // un 530 que venga de EBSA sin la cuenta en el programa queda como vino
                    }
                    // fall through: se cobra igual que el exceso de meta
                case MetasConsumo.CONCEPTO_EXCESO:
                    // Exceso sobre la meta (en el Caqueta, el 275): lo calcula aplicarMetasConsumo. El ahorro no
                    // descuenta, como alla: solo se informa en CLIENTE.SDA y en el JSON.
                    valorconcepto = MetasConsumo.numero(infoClienteSalida.gettablaClienteSalida_CONSUMOEXCEDENTE()) > 0
                            ? variables.ejecutarAjusteUnidades(MetasConsumo.numero(infoClienteSalida.gettablaClienteSalida_VALORCONSUMOADICIONAL()))
                            : 0;
                    valor21 += valorconcepto;
                    break;

                case 31:
                    valorconcepto = variables.pesosenergiareactiva;
                    valor21 += valorconcepto;
                    break;

                case 517://nuevo modelo para lo que ese subsidio contribucion veo es el 17 pero el 18 no existe como descripcion cual es realmente
                case 518://nuevo modelo para lo que ese subsidio contribucion
                case 18:
                case 17:
                    if (infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim().equals(""))
                    {
                        valorconcepto = 0;
                    }
                    else
                    {
                        valorconcepto = Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim().replace("-",""));
                        if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim())>0 ) {
                             actividad[0] = 'C';
                            valor21 += valorconcepto;
                        }
                         else {
                            actividad[0] = 'D';
                            valor21 -= valorconcepto;
                        }
                    }

                    break;

                case 509:
                    //llenar las variables para que el sistema rehaga los valores de este concepto con
                    valorconcepto = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
                    valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    //el proceso debe de ser descontando este valor al sistem para que se ejecute lo que se requiere
                    if (valor21 <= valorconcepto) {
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoRegistroSalida.settablaRegistroSalida_informe("Devol Aprt Dp Guaj ");
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Concepto 509 ;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Concepto 509 : Posicion Actual|" + VariablesGlobales.registroactual);
                        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoCobrosLiquidados.settablaCobrosRealizados_saldopendiente(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR());
                        infoCobrosLiquidados.escribir_TablaCobrosRealizados(conceptoactual);
                        valorconcepto = valor21;
                        valor21 = 0;
                        valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    } else {
                        valor21 = valor21 - valorconcepto;
                    }
                    break;
                case 626:
                case 627://queda este fundamento de la 627 aplicando igual que el 626
                    //llenar las variables para que el sistema rehaga los valores de este concepto con
                    valorconcepto = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
                    valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    //el proceso debe de ser descontando este valor al sistem para que se ejecute lo que se requiere
                    if (valor21 <= valorconcepto) {
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoRegistroSalida.settablaRegistroSalida_informe("DESCUENTO MES FOES ");
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Concepto 626-627 ;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Concepto 626 : Posicion Actual|" + VariablesGlobales.registroactual);
                        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoCobrosLiquidados.settablaCobrosRealizados_saldopendiente(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR());
                        infoCobrosLiquidados.escribir_TablaCobrosRealizados(conceptoactual);
                        valorconcepto = valor21;
                        valor21 = 0;
                        valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    } else {
                        valor21 = valor21 - valorconcepto;
                    }
                    break;
                case 903://queda este fundamento de la 903 es como un pago anticipado hay que preguntar cual es su verdadero orden si llega a ser mayor que el valor de los kw consumidos
                    //llenar las variables para que el sistema rehaga los valores de este concepto con
                    valorconcepto = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
                    valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    //el proceso debe de ser descontando este valor al sistem para que se ejecute lo que se requiere
                    if (valor21 <= valorconcepto) {
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoRegistroSalida.settablaRegistroSalida_informe("PAGO ANTICIPADOMES ");
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Concepto 903;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Concepto 903 : Posicion Actual|" + VariablesGlobales.registroactual);
                        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoCobrosLiquidados.settablaCobrosRealizados_saldopendiente(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR());
                        infoCobrosLiquidados.escribir_TablaCobrosRealizados(conceptoactual);
                        valorconcepto = valor21;
                        valor21 = 0;
                        valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    } else {
                        valor21 = valor21 - valorconcepto;
                    }
                    break;
                case 980://queda este fundamento de la 980 es como un pago anticipado hay que preguntar cual es su verdadero orden si llega a ser mayor que el valor de los kw consumidos
                    //llenar las variables para que el sistema rehaga los valores de este concepto con
                    valorconcepto = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
                    valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    //el proceso debe de ser descontando este valor al sistem para que se ejecute lo que se requiere
                    if (valor21 <= valorconcepto) {
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoRegistroSalida.settablaRegistroSalida_informe("PAGO 980 FOES ");
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Concepto 980;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Concepto 980 : Posicion Actual|" + VariablesGlobales.registroactual);
                        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoCobrosLiquidados.settablaCobrosRealizados_saldopendiente(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR());
                        infoCobrosLiquidados.escribir_TablaCobrosRealizados(conceptoactual);
                        valorconcepto = valor21;
                        valor21 = 0;
                        valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    } else {
                        valor21 = valor21 - valorconcepto;
                    }
                    break;
                case 988://queda este fundamento de la 980 es como un pago anticipado hay que preguntar cual es su verdadero orden si llega a ser mayor que el valor de los kw consumidos
                    //llenar las variables para que el sistema rehaga los valores de este concepto con
                    valorconcepto = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
                    valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    //el proceso debe de ser descontando este valor al sistem para que se ejecute lo que se requiere
                    if (valor21 <= valorconcepto) {
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoRegistroSalida.settablaRegistroSalida_informe("PAGO 988 FOES ");
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Concepto 988;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Concepto 988 : Posicion Actual|" + VariablesGlobales.registroactual);
                        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoCobrosLiquidados.settablaCobrosRealizados_saldopendiente(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR());
                        infoCobrosLiquidados.escribir_TablaCobrosRealizados(conceptoactual);
                        valorconcepto = valor21;
                        valor21 = 0;
                        valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    } else {
                        valor21 = valor21 - valorconcepto;
                    }
                    break;
                case 992:
                    //llenar las variables para que el sistema rehaga los valores de este concepto con
                    valorconcepto = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR().trim());
                    valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    //el proceso debe de ser descontando este valor al sistem para que se ejecute lo que se requiere
                    if (valor21 <= valorconcepto) {
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoRegistroSalida.settablaRegistroSalida_informe("DIU - FIU Periodos Anteriores ");
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Concepto 992 ;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Concepto 992 : Posicion Actual|" + VariablesGlobales.registroactual);
                        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                        infoCobrosLiquidados.settablaCobrosRealizados_saldopendiente(infoCobrosLiquidados.gettablaCobrosRealizados_VALOR());
                        infoCobrosLiquidados.escribir_TablaCobrosRealizados(conceptoactual);
                        valorconcepto = valor21;
                        valor21 = 0;
                        valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    } else {
                        valor21 = valor21 - valorconcepto;
                    }
                    break;

                case 110:
                    valor110 += valorconcepto;
                    break;

                case 607:
                case 608:

                    if (acobrar < 0) {
                        acobrar = 0;
                        valorconcepto = 0;
                    } else {
                            acobrar = variables.ejecutarAjusteUnidades(acobrar);//EjecutarAjusteEntero Ax:  ejecutarAjusteUnidades ajuste quita los decimales, pero puede dejar un cero 234.00256 -->  234.0
                            String ac = Integer.toString((int) acobrar); // se quita en cero que dejo la anterior funcion
                            pesosajuste = parseStringToInteger(ac.substring(ac.length() - 1, ac.length()));
                            if (pesosajuste >= 5) {
                                valorconcepto = (double) 10 - pesosajuste;
                                infoCobrosLiquidados.settablaCobrosRealizados_Conceptodecobro("608  ");
                                infoCobrosLiquidados.settablaCobrosRealizados_Indicadoractividad("C");
                                actividad[0] = 'C';
                            } else {
                                valorconcepto = pesosajuste;
                                infoCobrosLiquidados.settablaCobrosRealizados_Conceptodecobro("607  ");
                                infoCobrosLiquidados.settablaCobrosRealizados_idconcepto("000");
                                infoCobrosLiquidados.settablaCobrosRealizados_Indicadoractividad("D");
                                actividad[0] = 'D';
                            }
                    }
                    break;

                case 613:
                    if (parsearDecimal(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim())>=0) {
                        valorconcepto = calcularSubsidioEmpleado(variables.pesosenergia);
                    }else {
                        valorconcepto = calcularSubsidioEmpleado(variables.pesosenergia + parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim()));
                    }

                    valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    valor21 = valor21 - valorconcepto;
                    break;

                case 710:
                    valor710 += valorconcepto;
                    break;

                default:
                    if (infoCobrosLiquidados.gettablaCobrosRealizados_IDCONVENIO().equals("1")) {
                            //mirar para ebsa

                     //  cambiar para ebsa

                        //validar este vlor y esta liquidacion
                        // alerta esto es lo que indica diego que si el cliente es una cuenta tipo
                        //Variables.Pesosenergia

                        //toca mirar como es el cobro valorizado versus cobro de la liquidacion en pllemo, no si si el valorizado implica sumarle cuando es contribucion

                        if (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral()) == 1)
                        {
                            //esto era lo que esperaba observar de la regla del convenio cuando estan en P-V.. se aplica el convenio sobre la liquidacion del consumo menos el suncidio si es negativo toca mirar si se da para el que contribuye y mirar los reactivos como se comportarian en ese caso
                            double SubsidioRestado=0;
                            if(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim())<0) {
                                SubsidioRestado = parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim());
                            }
                            valorconcepto = ejecutarLiquidacionConvenio(variables.pesosenergia + SubsidioRestado, variables.pesosenergia, infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim());
                        }
                        else
                        {
                            //esto era lo que esperaba observar de la regla del convenio cuando estan en P-V.. se aplica el convenio sobre la liquidacion del consumo menos el suncidio si es negativo toca mirar si se da para el que contribuye y mirar los reactivos como se comportarian en ese caso
                            double SubsidioRestado=0;
                            if(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim())<0) {
                                SubsidioRestado = parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim());
                            }
                            valorconcepto = ejecutarLiquidacionConvenio(PesosEnergiaConvenio+SubsidioRestado, PesosEnergiaConvenio, infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim());
                         //algo diferente cuando es solo un kw
                                if (parseStringToDouble(infoClienteSalida.getTablaClienteSalida_CONSUMOFACTURADO()) > 0 && parseStringToDouble(infoClienteSalida.getTablaClienteSalida_CONSUMOFACTURADO()) < 2)
                                {
                                    if (!infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1CNCPTO().trim().equals("") && !infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2CNCPTO().trim().equals(""))
                                    {
                                        valorconcepto = valorconcepto  * 2;
                                    }
                                }
                                    PesosEnergiaReactConvenio=0;
                                    PesosEnergiaReactContrConvenio=0;
                                    PesosEnergiaConvenio=0;
                                    PesosEnergiaContrConvenio=0;
                                }
                                    //verificar si el consumo menor a los periodos a liquidar

                        valor_alumbradopublico = variables.ejecutarAjusteUnidades(valorconcepto) + "";
                        //ojo con este valor de conceptosolo si se toma el valor del alumbrado
                    } else {
                        if (infoCobrosLiquidados.gettablaCobrosRealizados_IDCONVENIO().equals("4")) {
                            valorconcepto = ejecutarLiquidacionOtros(variables.pesosenergia);
                        }//nuevo para sobre tasa energia
                        else {
                            escriba = 0;
                        }
                    }

                    if ((Integer.parseInt(infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim()) == 820) || ((Integer.parseInt(infoCobrosLiquidados.gettablaCobrosRealizados_CONCEPTODECOBRO().trim()) == 810)))
                        valorconcepto = 0;

                    break;
            }

            if (escriba > 0) {
                if (valorconcepto >= 0) {
                    valorconcepto = variables.ejecutarAjusteUnidades(valorconcepto);
                    infoCobrosLiquidados.settablaCobrosRealizados_Valor(("" + (int) valorconcepto).trim());
                } else
                    infoCobrosLiquidados.settablaCobrosRealizados_Valor(("" + (int) valorconcepto).trim());

                infoCobrosLiquidados.escribir_TablaCobrosRealizados(conceptoactual);
            }
            switch (actividad[0]) {
                default:
                    break;
                case 'C':
                    // case 'F':
                    if ((codconcepto != 0) && (codconcepto != 1) && (codconcepto != 2) && (codconcepto != 3) && (codconcepto != 4) && (codconcepto != 9) && (codconcepto != 8) && (codconcepto != 5))
                        SumatoriaDifADeuda += valorconcepto;

                    //if ((codconcepto != 8))
                        acobrar += valorconcepto;

                    if ((codconcepto != 0) && (codconcepto != 1) && (codconcepto != 2) && (codconcepto != 3) && (codconcepto != 4) && (codconcepto != 9) && (codconcepto != 8) && (codconcepto != 5))
                        acobrarsindeuda += variables.ejecutarAjusteUnidades(valorconcepto);
                    else
                        tienenI = 1;

                    break;
                case 'A':
                    acobrarAseo += valorconcepto;
                    break;

                case 'D':
                    // case 'F':
                    if ((codconcepto != 0) && (codconcepto != 1) && (codconcepto != 2) && (codconcepto != 3) && (codconcepto != 4) && (codconcepto != 9) && (codconcepto != 5))
                        SumatoriaDifADeuda -= valorconcepto;
                    acobrar -= variables.ejecutarAjusteUnidades(valorconcepto);
                    if ((codconcepto != 0) && (codconcepto != 1) && (codconcepto != 2) && (codconcepto != 3) && (codconcepto != 4) && (codconcepto != 9) && (codconcepto != 8))
                        acobrarsindeuda -= variables.ejecutarAjusteUnidades(valorconcepto);
                    else
                        tienenI = 1;

                    break;
                case 'Y':
                    acobrarAseo -= valorconcepto;
                    break;
            }
            --nroconceptos;
            ++conceptoactual;
        }
        infoCobrosLiquidados.Cerrar_TablaCobrosRealizados();

        if (acobrar >= 0) {//ax?
                infoClienteSalida.settablaClienteSalida_VALORFACTURADO(("" + (int) variables.ejecutarAjusteUnidades(acobrar)).trim());
        } else {
            infoClienteSalida.settablaClienteSalida_VALORFACTURADO("0");
        }
        //necesito que me modifiquen la estructura de esta tabla cliente salida
        infoClienteSalida.settablaClienteSalida_VALORFACTURADOASEO(("" + (int) variables.ejecutarAjusteUnidades(acobrarAseo)).trim());
        //if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALORFACTURADO()) < 0)

        return 1;
    }

    /**
     * Liquida el convenio del cliente segun la nueva estructura: la info de
     * hasta 3 convenios llega embebida directo en el medidor (CNVNIO1..CNVNIO3),
     * en vez de una tabla aparte indexada por primerconvenio/nroconvenios.
     *
     * SUPUESTO A CONFIRMAR (tal como lo describiste, todavia pendiente de
     * levantar la parametrizacion exacta con EBSA): se busca el UNICO convenio
     * (de los 3 posibles) cuyo CNCPTO coincide con 'conceptoBuscado', y se
     * liquida SOLO con ese -- ya no se suma ni se reparte entre "trimestral"
     * dividiendo pesosEnergia entre nroconvenios como hacia el codigo viejo.
     * Si esto cambia cuando definas la parametrizacion real, la parte que hay
     * que tocar es SOLO ejecutarLiquidacionConvenio (el "cual escoger");
     * calcularUnConvenio (el "como liquidar ese uno") no deberia cambiar.
     *
     * @param pesosEnergia            igual al Pesos_energia de la version anterior
     * @param pesosEnergiaValorizado  igual al Pesos_enerviaValorizado de la version anterior
     * @param codConcepto             el codigo de concepto que esta procesando el llamador
     *                                (el mismo con el que ya identifica que se trata de un
     *                                convenio) -- se compara contra CNVNIO1..3CNCPTO para
     *                                decidir cual de los 3 convenios ejecutar
     * @return el valor liquidado del convenio, o 0 si el cliente no tiene ningun
     *         convenio con ese concepto, o si su consumo no cae en el rango de ese convenio
     */
    double ejecutarLiquidacionConvenio(double pesosEnergia, double pesosEnergiaValorizado, String codConcepto) {
        variables.pesosenergia = pesosEnergia;

        String concepto1 = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1CNCPTO().trim();
        String concepto2 = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2CNCPTO().trim();
        String concepto3 = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3CNCPTO().trim();
        String buscado = codConcepto.trim();

        int numeroConvenio;
        if (concepto1.equals(buscado) && !concepto2.equals(buscado) && !concepto3.equals(buscado)) {
            numeroConvenio = 1;
        } else if (concepto2.equals(buscado)&& concepto2.equals(buscado) && !concepto3.equals(buscado)) {
            numeroConvenio = 2;
        } else if (concepto3.equals(buscado) && concepto2.equals(buscado) && concepto3.equals(buscado)) {
            numeroConvenio = 3;
        } else {
            return 0; // el cliente no tiene ningun convenio con ese concepto
        }

        return calcularUnConvenio(numeroConvenio, pesosEnergia, pesosEnergiaValorizado);
    }

    /**
     * Calcula el valor de UN convenio puntual (1, 2 o 3), leyendo sus 8 campos
     * directo del medidor. Misma logica F/P y R/V que ya tenias en la version
     * vieja (tabla aparte), solo que ahora corre UNA sola vez -- no hay bucle
     * sumando topes de varios convenios ni reparto por bimestral/trimestral.
     */
    private double calcularUnConvenio(int numeroConvenio, double pesosEnergia, double pesosEnergiaValorizado) {
        String tpovlor, tpoprcntje, vlorTxt, rngomnmoTxt, rngomxmoTxt, tpemnmoTxt, tpemxmoTxt;
        double SumavlorTxt=0.0;

        switch (numeroConvenio) {
            case 1:
                tpovlor = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1TPOVLOR().trim();
                tpoprcntje = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1TPOPRCNTJE().trim();
                if (infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1VLOR().trim().equals(""))
                    vlorTxt ="0";
                else
                     vlorTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1VLOR().trim().replace(",",".");
                SumavlorTxt = parsearDecimal(vlorTxt);
                rngomnmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1RNGOMNMO().trim();
                rngomxmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1RNGOMXMO().trim();
                tpemnmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1TPEMNMO().trim();
                tpemxmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO1TPEMXMO().trim();
                break;
            case 2:
                tpovlor = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2TPOVLOR().trim();
                tpoprcntje = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2TPOPRCNTJE().trim();

                if (infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2VLOR().trim().equals(""))
                    vlorTxt ="0";
                else
                    vlorTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2VLOR().trim().replace(",",".");

                SumavlorTxt += parsearDecimal(vlorTxt);

                rngomnmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2RNGOMNMO().trim();
                rngomxmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2RNGOMXMO().trim();
                tpemnmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2TPEMNMO().trim();
                tpemxmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO2TPEMXMO().trim();
                break;
            case 3:
                tpovlor = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3TPOVLOR().trim();
                tpoprcntje = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3TPOPRCNTJE().trim();

                if (infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3VLOR().trim().equals(""))
                    vlorTxt ="0";
                else
                vlorTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3VLOR().trim().replace(",",".");

                SumavlorTxt += parsearDecimal(vlorTxt);

                rngomnmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3RNGOMNMO().trim();
                rngomxmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3RNGOMXMO().trim();
                tpemnmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3TPEMNMO().trim();
                tpemxmoTxt = infoMedidorEntrada.gettablaMedidorEntrada_CNVNIO3TPEMXMO().trim();
                break;
            default:
                return 0;
        }

        double rangominimo = Double.parseDouble(rngomnmoTxt);
        double rangomaximo = Double.parseDouble(rngomxmoTxt);
        double topeminimo = Double.parseDouble(tpemnmoTxt);
        double topemaximo = Double.parseDouble(tpemxmoTxt);
        double valor = SumavlorTxt; // parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral());//dividirlo por el numero de meses
// se reemplasa Double.parseDouble(vlorTxt.contains(",") ? vlorTxt.replace(",", ".") : vlorTxt)

        double consumoenergia = Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim());

        // Sin rango definido: se liquida el valor fijo del convenio, tal cual.
        if ((rangominimo == 0) && (rangomaximo == 0)) {
           return valor * numeroConvenio;
            //antes se hacia sumatoria para procesar trimstral
        }

        // El consumo del cliente no cae en el rango de este convenio -> no aplica.
        if (!((consumoenergia == 0) || (consumoenergia >= rangominimo && consumoenergia <= rangomaximo))) {
            return 0;
        }

        if (tpovlor.equals("F")) {
            if (valor < topeminimo) return
                    topeminimo * numeroConvenio;
            if (valor > topemaximo) return
                    topemaximo * numeroConvenio;
            return valor;
        }

        if (tpovlor.equals("P")) {
            double temporal;
            if (tpoprcntje.equals("R")) {
                temporal = pesosEnergiaValorizado * valor / 100.0;
            } else if (tpoprcntje.equals("V")) {
                temporal = pesosEnergia * valor / 100.0;
            } else {
                return 0;
            }

            if (temporal > topemaximo) return topemaximo;
            if (temporal < topeminimo) return topeminimo;
            return variables.ejecutarAjusteUnidades(temporal);
        }

        return 0;
    }

    double ejecutarLiquidacionOtros(double pesosenergia) {
        double valor, temporal;
        variables.pesosenergia = pesosenergia;
        valor = Double.parseDouble(infoCobrosLiquidados.gettablaCobrosRealizados_PORCENTAJE().trim());
        temporal = variables.pesosenergia * valor / (double) 100;
        return (temporal);
    }

    double calcularSubsidioEmpleado(double pesosEnergia) { //si tiene subsidio quitarlo

        // necesitaria aqui entender lo de del verdadero tope maximo
        //
        double periodosLiquidados = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim());
        // Tope en pesos de cada empleado: TPECNSMOEMPLDO del plano, como SIEC (613 = min(energia, tope) - 2).
        // Los 600 kWh x tarifa quedan solo si el plano no trae el tope.
        double rangoMaximo = parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_TPECNSMOEMPLDO());
        if (rangoMaximo <= 0) {
            rangoMaximo = 600 * parsearDecimal(infoClienteEntrada.gettablaEntradaClientes_MDDOR1VLORKWH()) * periodosLiquidados;
        }
        infoCobrosLiquidados.settablaCobrosRealizados_rangomaximo(""+variables.ejecutarAjusteUnidades(rangoMaximo));

        double rangoMinimo = 2 * periodosLiquidados;

        boolean esEmpleadoEstratoAlto =  infoClienteEntrada.gettablaEntradaClientes_EMPLDO().trim().equals("S")  && Integer.parseInt(infoClienteEntrada.gettablaEntradaClientes_Estrato().trim()) >= 5;

        if (pesosEnergia > rangoMaximo) {
            if (esEmpleadoEstratoAlto) {
                double contribucionEnergia = parsearDecimal(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim());
                return rangoMaximo - rangoMinimo ;//llega sin contribucion llega plena - contribucionEnergia
            } else {
                return rangoMaximo - rangoMinimo;
            }
        }

        if (pesosEnergia <= rangoMinimo) {
            return 0;
        } else {
            if (esEmpleadoEstratoAlto) {
                double contribucionEnergia = parsearDecimal(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA().trim());
                return pesosEnergia  ;//- rangoMinimo
            } else {
                return pesosEnergia ;//- rangoMinimo
            }
        }
    }

    private long validarEstadoCliente(int clienteactual, boolean usarValidEstdRegNew, String tipovalidacion) { //Ax: usarValidEstdRegNew parametro para usar ValidarEstadoRegistroNUEVO

        int contadores;
        int medactual;
        int resultado = 0;
        String cadmedact;
        String cadnromed;

        cadnromed = infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores();

        cadmedact = infoClienteEntrada.gettablaEntradaClientes_primermedidor();

        contadores = parseStringToInteger(cadnromed);
        medactual = parseStringToInteger(cadmedact);
        while (contadores > 0) {
            contadores--;

            //nuevo, validar para AR

            if (validarCausaAR) {
                if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("A")) {
                    causaTem = infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA();
                }

                if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R") && causaTem.trim().equals("40")) {
                    infoRegistroSalida.settablaRegistroSalida_causadenolectura(causaTem);
                    variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";validarEstadoCliente;" + getPhoneDate() + "-" + getPhoneHour();
                    escribeResumenTiempo(variableResumenLiquidacion + " " + "validarEstadoCliente: Posicion Actual|" + VariablesGlobales.registroactual);
                    infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                }
                validarCausaAR = false;
            }

            resultado = evaluarEstadoMedidor(medactual, usarValidEstdRegNew, tipovalidacion);

            if (resultado > 0)
                return (resultado);

            ++medactual;
        }
        return 0;
    }

    private int evaluarEstadoMedidor(int numero, boolean usarValidEstdRegNew, String tipovalidacion) { //Ax: usarValidEstdRegNew parametro para usar ValidarEstadoRegistroNUEVO

        int registros;
        int reginicial;
        String cadregact;
        String cadnroreg;

        infoMedidorEntrada.lectura_TablaMedidorEntrada(numero);

        cadnroreg = infoMedidorEntrada.gettablaMedidorEntrada_Nroregistros().trim();
        cadregact = infoMedidorEntrada.gettablaMedidorEntrada_primerregistro().trim();

        registros = parseStringToInteger(cadnroreg.trim().equals("") ? "0" : cadnroreg);
        reginicial = parseStringToInteger(cadregact.trim().equals("") ? "0" : cadregact);

        while (registros > 0) {
            registros--;

            if (usarValidEstdRegNew) {
                if (validarEstadoRegistroNuevo(reginicial) == 0) {
                    return (reginicial);
                }
            } else {
                if (validarEstadoRegistro(reginicial, tipovalidacion) == 0) {
                    return (reginicial);
                }
            }
            ++reginicial;
        }
        return 0;
    }

    /**
     * Liquidacion automatica: al pasar a otra cuenta se borra la tarifa de reactiva. avanzarRegistro y
     * retrocedeRegistro recorren registros de otras cuentas y validarEstadoRegistro deja puesta la tarifa de
     * cualquier registro "R" que cruce; la cuenta siguiente, sin reactiva, quedaba pidiendo MDDOR2VLORKWH y no se
     * liquidaba (sin conceptos en CO_COBRO). Si la cuenta si trae reactiva, validarEstadoRegistro la vuelve a poner
     * al validar su registro "R".
     */
    private void limpiarTarifaReactivaSiCambiaCuenta(String cuenta) {
        String c = cuenta == null ? "" : cuenta.trim();
        if (!c.equals(cuentaTarifasAutomatica)) {
            apuntadortarifareactiva = 0;
            apuntadortarifaCT = 0;
            cuentaTarifasAutomatica = c;
        }
    }

    private int validarEstadoRegistro(int numero, String tipovalidacion) {
        //descomentar infoClienteEntrada.abrir_TablaEntradaClientes(infoClienteEntrada.getArchivo_TablaEntradaClientes());
        Log.e("INFO", "validarEstadoRegistro|numero: " + numero + "| variables.clienteactual : " + variables.clienteactual);
        infoClienteEntrada.lectura_TablaEntradaClientes(variables.clienteactual);
        infoRegistroSalida.lectura_TablaRegistroSalida(numero);
        infoRegistroEntrada.lectura_TablaRegistroDeEntrada(numero);
        if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R")) {
            apuntadortarifareactiva = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_tarifaliquidacion().trim());
        } else {
            apuntadortarifaactiva = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_tarifaliquidacion().trim());
        }

        if (infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim().length() != 0 && !infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim().equals("0")) {
            if (variableTomarDatosLectura)
                llenarRegistrosLeidos();
            return 1;
        }
        if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().length() != 0 && !infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("0")) {
            if (variableTomarDatosLectura)
                llenarRegistrosLeidos();
            return 2;
        }
        // nuevo procedimiento para impedir que lean los directos
        if (evaluarCargaInstalada(0) > 0 && infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().equals("L")) {
            if (variableTomarDatosLectura)
                llenarRegistrosLeidos();
            return 1;
        }
        return 0;
    }

    private int validarEstadoRegistroNuevo(int numero) {//666

        infoClienteEntrada.lectura_TablaEntradaClientes(variables.clienteactual);
        //nuevo para leer el archivo del cliente de salida

        infoRegistroSalida.lectura_TablaRegistroSalida(numero);
        infoRegistroEntrada.lectura_TablaRegistroDeEntrada(numero);

        if (infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim().length() != 0 && !infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim().equals("0")) {
            //esto se tendra que cambiar por una metodologia de gaurdar liquidacon antes o recorrr medidas antes de enviar
            llenarRegistrosLeidos();
            return 1;
        }
        if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().length() != 0 && !infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("0")) {
            llenarRegistrosLeidos();
            return 2;
        }
        return (0);
    }

    private void llenarRegistrosLeidos() {
        if (nroContador1.trim().equals("")) {
            nroContador1 = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador();
            TipoEnergia1 = infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia();
            idContador1 = infoRegistroSalida.gettablaRegistroSalida_CONSECUTIVO();
            lecturaTomada1 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();
            causadenolectura1 = String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
            intentos1 = infoRegistroSalida.gettablaRegistroSalida_INTENTOS();
            lecturaModificada11 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim());
            lecturaModificada21 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim());
            digitos1 = String.format("%1$1s", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim());
            criticaPDA1 = infoRegistroSalida.gettablaRegistroSalida_LEIDO();
            lecturaAnterior1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior();
            //se comenta en el codigo de EC no esta TipoMedida1 = infoRegistroEntrada...gettablaRegistroDeEntrada_Tipomedida();//tipoDeMedidor
            if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().equals("N"))
                PromedioCliente1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente();
            else
                PromedioCliente1 = infoRegistroEntrada.gettablaRegistroDeEntrada_promedioNormalizado();
        } else {
            if (nroContador2.trim().equals("")) {// && (parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_Nroregistros().trim()) > 1 || parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_NRODEMEDIDORES().trim()) > 1)) {
                nroContador2 = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador();
                idContador2 = infoRegistroEntrada.gettablaRegistroDeEntrada_contador();
                lecturaTomada2 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();

                if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R") && causadenolectura1.trim().equals("40")) {
                    causadenolectura2 = causadenolectura1;
                } else {
                    causadenolectura2 = String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
                }

                intentos2 = infoRegistroSalida.gettablaRegistroSalida_INTENTOS();
                lecturaModificada12 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim());
                lecturaModificada22 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim());
                digitos2 = String.format("%1$1s", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim());
                criticaPDA2 = infoRegistroSalida.gettablaRegistroSalida_LEIDO();
                lecturaAnterior2 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior();
                // TipoMedida2= infoRegistroEntrada...gettablaRegistroDeEntrada_Tipomedida();
                PromedioCliente2 = infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente();
                if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().equals("N"))
                    PromedioCliente2 = infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente();
                else
                    PromedioCliente2 = infoRegistroEntrada.gettablaRegistroDeEntrada_promedioNormalizado();
            } else {
                if (nroContador3.trim().equals("")) {// && (parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_Nroregistros().trim()) > 1 || parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_NRODEMEDIDORES().trim()) > 1)) {
                    nroContador3 = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador();
                    idContador3 = infoRegistroEntrada.gettablaRegistroDeEntrada_contador();
                    lecturaTomada3 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();
                    causadenolectura3 = String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
                    intentos3 = infoRegistroSalida.gettablaRegistroSalida_INTENTOS();
                    lecturaModificada13 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim());
                    lecturaModificada23 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim());
                    digitos3 = String.format("%1$1s", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim());
                    criticaPDA3 = infoRegistroSalida.gettablaRegistroSalida_LEIDO();
                    lecturaAnterior3 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior();
                    // TipoMedida3 = infoRegistroEntrada...gettablaRegistroDeEntrada_Tipomedida();

                    if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().equals("N"))
                        PromedioCliente3 = infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente();
                    else
                        PromedioCliente3 = infoRegistroEntrada.gettablaRegistroDeEntrada_promedioNormalizado();
                } else {
                    nroContador4 = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador();
                    idContador4 = infoRegistroEntrada.gettablaRegistroDeEntrada_contador();
                    lecturaTomada4 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();
                    causadenolectura4 = String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
                    intentos4 = infoRegistroSalida.gettablaRegistroSalida_INTENTOS();
                    lecturaModificada14 = String.format("%1$10s",
                            infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim());
                    lecturaModificada24 = String.format("%1$10s",
                            infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim());
                    digitos4 = String.format("%1$1s", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim());
                    criticaPDA4 = infoRegistroSalida.gettablaRegistroSalida_LEIDO();
                    lecturaAnterior4 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior();
                    if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().equals("N"))
                        PromedioCliente4 = infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente();
                    else
                        PromedioCliente4 = infoRegistroEntrada.gettablaRegistroDeEntrada_promedioNormalizado();

                    // TipoMedida4 = infoRegistroEntrada...gettablaRegistroDeEntrada_Tipomedida();
                }
            }
        }
    }

    private int evaluarCargaInstalada(double consumoafacturar) {// [Ma] por aca se pudo meter

        if (infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X") )//|| Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal().trim()) > 0( Convert.ToInt32(InfoMedidorEntrada.E_CONTAD_ID_CORTADO) == 1)
        {
            if (Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal().trim()) > 0) {
                variables.consumoactual = Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal());
            }

            return (1);
        }
        return (0);
    }

    private int escribirTablasSalida() {
        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";escribirTablasSalida;" + getPhoneDate() + "-" + getPhoneHour();
        escribeResumenTiempo(variableResumenLiquidacion + " " + "escribirTablasSalida: Posicion Actual|" + VariablesGlobales.registroactual);

        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
        infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
        medidorSalida.escribir_TablaContadorSalida(variables.contadoractual);
        return 1;
    }

    private void tomarFechaSistema(String amd, String hm) {
        Date date = FechaTrabajo.hoy(); // fecha de lectura: la de trabajo si es Administrador o Global
        SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd");
        String formatteDate = df.format(date);

        variables.amd = formatteDate;

        Date dt = new Date();
        SimpleDateFormat hf = new SimpleDateFormat("HHmmss");
        String formatteHour = hf.format(dt.getTime());

        variables.hm = formatteHour;
    }

    private void visualizarInformacionCliente(int estado) {
        if (indicadorManual == 1) {
            Log.e("INFO", "Retorno porque el inidicador manual esta en 1");
            return;
        }

        int estadolectura;
        String puntero = "";
        String mensajepantalla = "";
        String lecturaofacturacion = "F";
        String implote;
        validarUbicacionContraPredioActual();
        borrarListaInformacionCliente();

        if (variables.impresionenlote == 1)
            implote = "IL";
        else
            implote = "";

        switch (estado) {
            case 0:
                if (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_nrocobros().trim()) > 0) {
                    lecturaofacturacion = "L";
                }

                mensajepantalla = (variables.contadoractual - parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_primermedidor().trim()) + 1)
                        + "-" + infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores()  + "- >" + lecturaofacturacion + "-" + implote;

                if ((variables.direcciondelectura == variables.haciaadelante)) {
                    puntero = "=>>";
                } else {
                    puntero = "<<=";
                }
                break;
            case 1:// Proceso Verificacion
                puntero = "VERIFICA";
                break;
            case 2:// Proceso Lecturas
                puntero = "LECTURA";
                break;
            case 3:// Proceso Finalizar
                puntero = "CONCLUIDO";
                break;
            case 4:// proceso bloqueo:
                puntero = "TERMINADO";
                break;
        }

        arma_cuentasGps[0] = infoClienteEntrada.gettablaEntradaClientes_anio().trim();
        arma_cuentasGps[1] = infoClienteEntrada.gettablaEntradaClientes_mes().trim();
        String temp = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim();
        arma_cuentasGps[2] = temp;

        lblpuntero.setText("[" + puntero + " " + VariablesGlobales.registroactual + " / "
                + infoMedidorEntrada.getTotal_TablaMedidorEntrada() + "]");

        if (infoClienteEntrada.gettablaEntradaClientes_Actividad().trim().equals("99")) {
            pintarChat(R.drawable.chat_msg_si);
        }else {
            pintarChat(R.drawable.chat_msg_no);
        }
        actualizarBadgeMensajes();

        temp = infoClienteEntrada.gettablaEntradaClientes_Ruta().trim();
        arma_cuentasGps[3] = temp;

        // Medidor en grande: es lo que el lector identifica en la calle.
        txtMedidorCuenta.setText("MED " + infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim());

        tablaResumen.refreshDrawableState();
        llenarListaCliente("DIRECCION", infoClienteEntrada.gettablaEntradaClientes_Direccion().trim());
        llenarListaCliente("NOMBRE", infoClienteEntrada.gettablaEntradaClientes_Nombre().substring(0, 47).trim());

        temp = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        llenarListaCliente("CUENTA", temp);
        arma_cuentasGps[4] = temp;
        temp = infoClienteEntrada.gettablaEntradaClientes_Ciclo().trim();

        if (temp.length() > 3) {
            arma_cuentasGps[5] = temp.substring(0, 3);
        } else {
            arma_cuentasGps[5] = temp;
        }

        llenarListaCliente("RUTA", infoClienteEntrada.gettablaEntradaClientes_Ruta().trim());

     // if (parseStringToInteger(temp.trim()) == 83 || parseStringToInteger(temp.trim()) == 80 || parseStringToInteger(temp.trim()) == 81 || parseStringToInteger(temp.trim()) == 82 || parseStringToInteger(temp.trim()) == 60 || parseStringToInteger(temp.trim()) == 74 || infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R"))

        llenarListaCliente("CLASE SERVICIO", infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio());
        llenarListaCliente("SENTIDO RUTA", textoSentidoRuta(puntero));
        if (txtTituloLectura != null) txtTituloLectura.setText("Ruta " + infoClienteEntrada.gettablaEntradaClientes_Ruta().trim());
        // Tipo de medida siempre visible en la tarjeta: REACTIVA en rojo, ACTIVA en verde, texto blanco
        // (antes amarillo oliva 154,154,0, ilegible al sol). lblInfoMedida conserva su uso: lo pueden
        // reemplazar POSTAL/PROVISIONAL/CORTADO..., por eso el tipo va aparte.
        boolean reactiva = infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R");
        if (txtTipoMedida != null) {
            txtTipoMedida.setText(reactiva ? "REACTIVA" : "ACTIVA");
            txtTipoMedida.setBackgroundResource(reactiva ? R.drawable.bg_chip_reactiva : R.drawable.bg_chip_activa);
        }
        // ACTIVA/REACTIVA ya esta en la tarjeta: lblInfoMedida solo aparece para estados especiales
        // (POSTAL, PROVISIONAL, INTEGRA., TESTIGO, CORTADO), que se asignan mas abajo.
        lblInfoMedida.setText("");
        lblInfoMedida.setVisibility(View.GONE);

        if (terminal.trim().equals("354379550180590") || terminal.trim().equals("351007491579959") || terminal.trim().equals("351007492166830")
        || terminal.trim().equals("358767141019390") || terminal.trim().equals("868995078034487")
                || terminal.trim().equals("868995078034628")
        ) {
            if (infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim().equals(""))
                 infoRegistroEntrada.settablaRegistroDeEntrada_Lecturaanterior("0");

            if (infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim().equals(""))
                infoRegistroEntrada.settablaRegistroDeEntrada_Consumopromediocliente("0");
            if (infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim().equals(""))
                infoRegistroEntrada.settablaRegistroDeEntrada_Factormultipicacion("1");

            int Maximo= parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim())+ (parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim()));

            llenarListaCliente("PARA LEER", infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim() + "-" + infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim() + "-" + (Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())/Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim()))+ "  "+ Maximo);
            llenarListaCliente("NUEVOS CAMP", infoRegistroEntrada.gettablaRegistroDeEntrada_LQDA_CSMO() + "-" + infoRegistroEntrada.gettablaRegistroDeEntrada_PRMDIO().trim() + "-" + infoRegistroEntrada.gettablaRegistroDeEntrada_LI_BNDA_RES().trim() + "-" + infoRegistroEntrada.gettablaRegistroDeEntrada_LS_BNDA_RES());
        }

        llenarListaCliente("TIPO MEDIDA", infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida());// infoMedidorEntrada.ECONTADTIPOMEDIDOR.trim());
        llenarListaCliente("TIPO DESVIA", infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion());// infoMedidorEntrada.ECONTADTIPOMEDIDOR.trim());
        //[enerca] if (infoClienteEntrada.gettablaEntradaClientes_OBLIGANOVEDAD().trim().equals("S"))

        //[enerca] if (!infoClienteEntrada.gettablaEntradaClientes_MENSAJENOVEDAD().substring(0, 1).equals("V")
        // && !infoClienteEntrada.gettablaEntradaClientes_MENSAJENOVEDAD().substring(0, 1).equals(" "))

        if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("L"))
            llenarListaCliente("OBSERVAC. ANT.", infoMedidorEntrada.gettablaMedidorEntrada_obsercorte() + " Proc." + "LECTURAS");
        else if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E"))
            llenarListaCliente("OBSERVAC. ANT.", infoMedidorEntrada.gettablaMedidorEntrada_obsercorte() + " Proc." + "ENTREGAS");
        else
            llenarListaCliente("OBSERVAC. ANT.", infoMedidorEntrada.gettablaMedidorEntrada_obsercorte() + " Proc." + "FACTURACION");

        // llenarListaCliente("Observacion Ant",
        // infoMedidorEntrada.ECONTADOBSERCORTE+" Proc."+);
        llenarListaCliente("CONTADORES", mensajepantalla);

        estadolectura = validarEstadoRegistro(VariablesGlobales.registroactual, "L");

        if (estadolectura == 1) {
            llenarListaCliente("LECTURA", infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim());
        } else {
            if (estadolectura == 2) {
                if (anomaliaDeLectura.abrir_AnomaliaDeNoLectura(anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura())) {
                    anomaliaDeLectura.setEncontro_AnomaliaDeNoLectura(0);
                    anomaliaDeLectura.buscarbinario_AnomaliaDeNoLectura(infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA());
                    anomaliaDeLectura.Cerrar_AnomaliaDeNoLectura();
                }

                llenarListaCliente("ANOMALIA NO LECT", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA() + "->"
                        + anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION());
            }
        }

        if (infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim().equals("") || infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim().equals("0")) {
            VariablesGlobales.intcontroltexto = 6;
        } else {
            VariablesGlobales.intcontroltexto = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim());
        }

        if (!infoRegistroSalida.gettablaRegistroSalida_INFORME().trim().equals("")) {
            puntero = infoRegistroSalida.gettablaRegistroSalida_INFORME();
            llenarListaCliente("INFORME", infoRegistroSalida.gettablaRegistroSalida_INFORME().trim());
            Log.e("INFO", "INFORME|" + infoRegistroSalida.gettablaRegistroSalida_INFORME().trim() + "|FIN");
            if (infoRegistroSalida.gettablaRegistroSalida_INFORME().contains("CAMBIO DIGITOS")) {
                VariablesGlobales.intcontroltexto = parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_INFORME().trim().substring(infoRegistroSalida.gettablaRegistroSalida_INFORME().trim().indexOf(":") + 1, infoRegistroSalida.gettablaRegistroSalida_INFORME().trim().length()));
                txtElectura.setFilters(new InputFilter[]{new InputFilter.LengthFilter(VariablesGlobales.intcontroltexto)});
            }
        } else {
            Log.e("INFO", "max length: " + parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim()));
            if (parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim()) != 0) {
                txtElectura.setFilters(new InputFilter[]{new InputFilter.LengthFilter(parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim()))});
            }
        }
        llenarListaCliente("DIGITOS", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim());
        if (!infoRegistroSalida.gettablaRegistroSalida_COMENTARIO1().trim().equals("")) {
            llenarListaCliente("COMENTARIO", infoRegistroSalida.gettablaRegistroSalida_COMENTARIO1().trim());
        }

        llenarListaCliente("MARCA", infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA().trim());
        if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("L"))
            llenarListaCliente("PROCESO", "SOLO LECTURA");
        else if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E"))
            llenarListaCliente("PROCESO", "Solo Entrega");
        else
            llenarListaCliente("ESTADO PROCESO", "FACTURACION");
        actualizarDistanciaPredio(); // distancia de ESTA cuenta (antes quedaba la de la anterior hasta mover el GPS)

        imagenLiquid_1.setImageResource(android.R.color.transparent);

        if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("P")) {
            imagenLiquid_1.setImageResource(R.drawable.imagen_postal);
            lblInfoMedida.setTextColor(Color.rgb(0, 0, 255));
            lblInfoMedida.setText("POSTAL");
            lblInfoMedida.setVisibility(View.VISIBLE);
        } else if (infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X")
                || infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("Z")
                || infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("S")) {
            imagenLiquid_1.setImageResource(R.drawable.imagen_contratada);
            lblInfoMedida.setTextColor(Color.rgb(255, 128, 0));
            lblInfoMedida.setText("PROVISIONAL");//DIRECTO
            lblInfoMedida.setVisibility(View.VISIBLE);
            txtElectura.setText("0");
        } else if (infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim().equals("IC")) {
            imagenLiquid_1.setImageResource(R.drawable.imagen_integrador);
            lblInfoMedida.setTextColor(Color.rgb(255, 0, 128));
            lblInfoMedida.setText("INTEGRA.");
            lblInfoMedida.setVisibility(View.VISIBLE);
        } else if (infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT")) {
            imagenLiquid_1.setImageResource(R.drawable.imagen_testigo);
            lblInfoMedida.setTextColor(Color.rgb(102, 0, 204));
            lblInfoMedida.setText("TESTIGO");
            lblInfoMedida.setVisibility(View.VISIBLE);
        } else if (infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")) {
            imagenLiquid_1.setImageResource(R.drawable.imagen_cortado);
            lblInfoMedida.setTextColor(Color.rgb(255, 0, 0));
            lblInfoMedida.setText("CORTADO");
            lblInfoMedida.setVisibility(View.VISIBLE);
        } else if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("N")) {
            // no imprime factura
        } else {
            imagenLiquid_1.setImageResource(android.R.color.transparent);
        }

        //[enerca]if (infoClienteEntrada.gettablaEntradaClientes_OBLIGANOVEDAD().trim().equals("S"))
        // else

        if (VariablesGlobales.habilitadaimpresora == 0) {
            pintarImpresora(R.drawable.impresora_ko);
        } else {
            if (EsImpresora521 == 1)
                pintarImpresora(R.drawable.impresora_ok521);//.impresora_ok);
            else
                pintarImpresora(R.drawable.impresora_ok420);//.impresora_ok);
        }

        if (infoRegistroSalida.gettablaRegistroSalida_NROCONTADOR().trim().length() != 0 && infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().length() == 0) {
            if ((infoRegistroSalida.gettablaRegistroSalida_NROCONTADOR().trim()).replaceFirst("^0*", "").equals("")) { //rx
                medidorCero = true;
            } else {
                medidorCero = false;
            }
        }
    }

    private TextView txtTituloLectura;

    /** Junto a la lectura: registro actual / total y el sentido de la ruta (lo que antes era "[=>> n / N]"). */
    private String textoSentidoRuta(String puntero) {
        String p = puntero == null ? "" : puntero.trim();
        String sentido = "=>>".equals(p) ? "→ adelante" : "<<=".equals(p) ? "← atrás" : p.toLowerCase(java.util.Locale.ROOT);
        return VariablesGlobales.registroactual + " / " + infoMedidorEntrada.getTotal_TablaMedidorEntrada()
                + (sentido.isEmpty() ? "" : "\n" + sentido);
    }

    // Campos que van a la tarjeta del cliente y no como fila del detalle.
    private static final java.util.Set<String> CAMPOS_TARJETA = new java.util.HashSet<>(java.util.Arrays.asList(
            "DIRECCION", "NOMBRE", "CUENTA", "MARCA", "SENTIDO RUTA"));
    // Campos que exigen atencion del lector: fila resaltada.
    private static final java.util.Set<String> CAMPOS_ALERTA = new java.util.HashSet<>(java.util.Arrays.asList(
            "ANOMALIA NO LECT", "OBLIGA GPS", "OBLIGA OCR", "COMENTARIO"));

    /**
     * Agrega una fila Campo/Valor al detalle del cliente. Las filas se reutilizan entre cuentas
     * (antes se creaban ~19 TableRow y ~38 TextView en cada cambio de cuenta).
     */
    private void llenarListaCliente(String campo, String valor) {
        String v = valor == null ? "" : valor;
        if (CAMPOS_TARJETA.contains(campo)) {
            TextView destino;
            String texto = v;
            switch (campo) {
                case "CUENTA":
                    destino = txtCabCuenta;
                    texto = "Cta " + v;
                    break;
                case "NOMBRE":
                    destino = txtCabNombre;
                    break;
                case "MARCA":
                    destino = txtCabMarca;
                    texto = "Marca: " + v;
                    break;
                case "SENTIDO RUTA":
                    destino = txtSentidoRuta;
                    break;
                default:
                    destino = txtCabDireccion;
            }
            if (destino != null) {
                destino.setText(texto);
                return;
            }
        }
        View fila;
        if (filasDetalleUsadas < filasDetalle.size()) {
            fila = filasDetalle.get(filasDetalleUsadas);
        } else {
            fila = getLayoutInflater().inflate(R.layout.item_dato_cliente, tablaResumen, false);
            filasDetalle.add(fila);
            tablaResumen.addView(fila);
        }
        filasDetalleUsadas++;
        ((TextView) fila.findViewById(R.id.txtCampoDato)).setText(campo);
        ((TextView) fila.findViewById(R.id.txtValorDato)).setText(v);
        // Valor vacio con alerta (p.ej. sin comentario) no se resalta.
        boolean alerta = CAMPOS_ALERTA.contains(campo) && !v.trim().isEmpty();
        fila.setBackgroundResource(alerta ? R.drawable.bg_fila_alerta : R.drawable.bg_fila_dato);
        fila.setVisibility(View.VISIBLE);
    }

    private void borrarListaInformacionCliente() {
        if (tablaResumen == null) {
            Log.e("borrarLista", "tablaResumen es null -- revisar donde se inicializa");
            return;
        }
        Runnable limpiar = () -> {
            for (View f : filasDetalle) f.setVisibility(View.GONE);
            if (scroll != null) scroll.scrollTo(0, 0); // cada cuenta arranca arriba
            filasDetalleUsadas = 0;
            if (txtCabCuenta != null) txtCabCuenta.setText("");
            if (txtCabNombre != null) txtCabNombre.setText("");
            if (txtCabDireccion != null) txtCabDireccion.setText("");
            if (txtCabMarca != null) txtCabMarca.setText("");
            if (txtSentidoRuta != null) txtSentidoRuta.setText("");
        };
        // Igual que antes: si ya estamos en el hilo UI se ejecuta en el acto.
        runOnUiThread(limpiar);
    }

    private int leerInformacionUsuario(int tipo) {
        // Cuenta nueva: se vuelve a evaluar. Si los planos no coinciden se bloquea de nuevo al final.
        UtilPlanos.liberarEscrituras();
        switch (tipo) {
            case 1:
                Log.e("INFO", "inicia validar cliente: " + VariablesGlobales.registroactual);
                infoRegistroEntrada.lectura_TablaRegistroDeEntrada(VariablesGlobales.registroactual);
                variables.contadoractual = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_contador().trim());
                variables.clienteactual = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_cliente().trim());
                infoClienteEntrada.lectura_TablaEntradaClientes(variables.clienteactual);
                infoMedidorEntrada.lectura_TablaMedidorEntrada(variables.contadoractual);
                Log.e("INFO", "inicia validar cliente 2: " + variables.clienteactual);
                break;
            case 2:
                infoMedidorEntrada.lectura_TablaMedidorEntrada(variables.contadoractual);
                variables.clienteactual = parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_cliente().trim());
                VariablesGlobales.registroactual = parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro().trim());
                infoRegistroEntrada.lectura_TablaRegistroDeEntrada(VariablesGlobales.registroactual);
                infoClienteEntrada.lectura_TablaEntradaClientes(variables.clienteactual);
                break;
            case 3:
                infoClienteEntrada.lectura_TablaEntradaClientes(variables.clienteactual);
                variables.contadoractual = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_primermedidor().trim());
                infoMedidorEntrada.lectura_TablaMedidorEntrada(variables.contadoractual);
                VariablesGlobales.registroactual = parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro().trim());
                infoRegistroEntrada.lectura_TablaRegistroDeEntrada(VariablesGlobales.registroactual);
                break;
        }

        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
        infoClienteSalida.lectura_TablaClienteSalida(variables.clienteactual);
        medidorSalida.lectura_TablaContadorSalida(variables.contadoractual);
        Log.e("INFO", "inicia leyo salidas 1: " + variables.clienteactual);

        /** Actualmente funcionando en terreno **/
        cod_cuentaUlt_foto = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        mesUlt_foto = infoClienteEntrada.gettablaEntradaClientes_mes().trim();
        nrocontadordb = infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim();

        int conceptoactual = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_primercobro().trim());
        int nroconceptos = parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_nrocobros().trim());
        infoCobrosLiquidados.abrir_TablaCobrosRealizados(infoCobrosLiquidados.getArchivo_TablaCobrosRealizados());
        int concuerda = 0;

        for (int x = 0; x < nroconceptos; x++) {
            infoCobrosLiquidados.lectura_TablaCobrosRealizados(conceptoactual);
            if (infoClienteEntrada.gettablaEntradaClientes_Cuenta().equals(infoCobrosLiquidados.gettablaCobrosRealizados_NROCUENTACLIENTE())) {
                concuerda++;
            }
            conceptoactual++;
        }
        Log.e("INFO", "inicia leyo conceptos 1: " + variables.clienteactual);

        validarUbicacionContraPredioActual();
        Log.e("INFO","leerInformacionUsuario() MODO: " + MODO);
        if(MODO.equals("MANU") || MODO.isEmpty()){
            // Verificar si este cliente requiere foto OCR obligatoria
            if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("")) {
                verificarFotoObligatoriaAlCargarCliente();
            }
        }
        if (infoClienteSalida.gettablaClienteSalida_CUENTA().trim().equals(medidorSalida.gettablaContadorSalida_CUENTA().trim())
                && infoClienteSalida.gettablaClienteSalida_CUENTA().trim().equals(infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim())
                && infoClienteSalida.gettablaClienteSalida_CUENTA().trim().equals(infoRegistroEntrada.gettablaRegistroDeEntrada_CUENTA().trim())
                && infoClienteSalida.gettablaClienteSalida_CUENTA().trim().equals(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim())
                && infoClienteSalida.gettablaClienteSalida_CUENTA().trim().equals(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim())
                && concuerda == nroconceptos) {
            Log.e("INFO", "todo ok en leer planos 1: " + variables.clienteactual);
            return 1;
        } else {
            int resultado1 = cualEsDiferente(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim(), infoClienteSalida.gettablaClienteSalida_CUENTA().trim(),
                    infoMedidorEntrada.gettablaMedidorEntrada_Cuenta().trim(), medidorSalida.gettablaContadorSalida_CUENTA().trim(),
                    infoRegistroEntrada.gettablaRegistroDeEntrada_CUENTA().trim(), infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim());
            Log.e("INFO", "ReparaRegis|CS y conS: " + infoClienteSalida.gettablaClienteSalida_CUENTA().trim() + ".equals(" + medidorSalida.gettablaContadorSalida_CUENTA().trim() +
                    "&& CS y rs " + infoClienteSalida.gettablaClienteSalida_CUENTA().trim() + ".equals(" + infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim() +
                    "&& cs y re " + infoClienteSalida.gettablaClienteSalida_CUENTA().trim() + ".equals(" + infoRegistroEntrada.gettablaRegistroDeEntrada_CUENTA().trim() +
                    "&& cs y clE" + infoClienteSalida.gettablaClienteSalida_CUENTA().trim() + ".equals(" + infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() +
                    "&& cs y ce " + infoClienteSalida.gettablaClienteSalida_CUENTA().trim() + ".equals(" + infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() +
                    "&&" + concuerda + "==" + nroconceptos + " Diferente es " + resultado1);

            // Antes aqui se ponia en INFORME (30 caracteres) todo el texto de diagnostico: el registro en memoria
            // quedaba invalido y cualquier escritura posterior se rechazaba. El diagnostico ya queda en el Log de arriba.

            int respRep = repararRegistrador(resultado1);
            if (respRep != 1) {
                String cuentaMal = infoClienteEntrada.gettablaEntradaClientes_Cuenta();
                UtilPlanos.bloquearEscrituras("cuenta " + (cuentaMal == null ? "" : cuentaMal.trim()) + ", plano diferente " + resultado1);
                avisarCuentasDesalineadas(cuentaMal);
            }
            return respRep;
        }
    }

    public int repararRegistrador(int PlanoMalo) {
        try {
            if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("") && infoClienteSalida.gettablaClienteSalida_HORAIMPRESION().trim().equals("")
                    && !infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim().equals(infoClienteSalida.gettablaClienteSalida_CUENTA().trim())) {
                int posReparar = parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro());

                // Se parte de la fila destino tal como esta en disco: solo cambian los campos de abajo
                // (antes se escribian ahi los demas campos del registro que hubiera quedado en memoria).
                infoRegistroSalida.lectura_TablaRegistroSalida(posReparar);
                infoRegistroSalida.settablaRegistroSalida_cliente(infoMedidorEntrada.gettablaMedidorEntrada_cliente().trim());
                infoRegistroSalida.settablaRegistroSalida_contador(infoClienteEntrada.gettablaEntradaClientes_primermedidor().trim());
                infoRegistroSalida.settablaRegistroSalida_cuenta(infoClienteSalida.gettablaClienteSalida_CUENTA().trim());
                //alerta que podemos hacer aqui
                infoRegistroSalida.settablaRegistroSalida_nrocontador(infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador());
                infoRegistroSalida.settablaRegistroSalida_marca(infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA());
                infoRegistroSalida.settablaRegistroSalida_consecutivo(infoRegistroEntrada.gettablaRegistroDeEntrada_contador());
                infoRegistroSalida.settablaRegistroSalida_consumotomado("0");
                infoRegistroSalida.settablaRegistroSalida_intentos("0");
                infoRegistroSalida.settablaRegistroSalida_leido("");
                infoRegistroSalida.settablaRegistroSalida_informe("DEBE RECUPERAR-REPARADO GSS"); // cabe en los 30 de INFORME
                if (!infoRegistroSalida.escribir_TablaRegistroSalida(posReparar)) {//repara registrador
                    // No se escribio: no se mueve ningun apuntador y la memoria vuelve a lo que hay en disco.
                    infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                    utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|[MenuDeLiquidacion]repararRegistrador()|No se pudo reparar el registrador en " + posReparar);
                    ArchivosCorruptos = 1;
                    return 0;
                }
                VariablesGlobales.pos_registrador = posReparar;
                variables.totalprediosleidos = variables.totalprediosleidos - 1;
                VariablesGlobales.registroactual = VariablesGlobales.pos_registrador;
                String[] time = getTimeError().split("\\|");
                utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|" + Ciclo.substring(0, 3) + "|" + infoClienteEntrada.gettablaEntradaClientes_mes() + "|" + infoClienteEntrada.gettablaEntradaClientes_anio() + "|" +
                        serialPDA + "|" + "[MenuDeLiquidacion]repararRegistrador()|" + "Se repara registrador " + "|" + time[0] + "|" + time[1] + "|");
                infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.pos_registrador);
                ArchivosCorruptos = 0;
                return 1;
            } else {
                if (PlanoMalo == 5)//nos indica que el plano que se daño es registros salida y se podria recuperar
                {
                    int posReparar = parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro());
                    // Se parte de la fila destino tal como esta en disco: solo cambian los campos de abajo.
                    infoRegistroSalida.lectura_TablaRegistroSalida(posReparar);
                    infoRegistroSalida.settablaRegistroSalida_cliente(infoMedidorEntrada.gettablaMedidorEntrada_cliente().trim());
                    infoRegistroSalida.settablaRegistroSalida_contador(infoClienteEntrada.gettablaEntradaClientes_primermedidor().trim());
                    infoRegistroSalida.settablaRegistroSalida_cuenta(infoClienteSalida.gettablaClienteSalida_CUENTA().trim());
                    infoRegistroSalida.settablaRegistroSalida_nrocontador(infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador());
                    infoRegistroSalida.settablaRegistroSalida_marca(infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA());
                    infoRegistroSalida.settablaRegistroSalida_consecutivo(infoRegistroEntrada.gettablaRegistroDeEntrada_contador());
                    infoRegistroSalida.settablaRegistroSalida_consumotomado(infoClienteSalida.getTablaClienteSalida_CONSUMOFACTURADO().trim());
                    //sacar la lectura asi:
                    int LecturatomadaNueva = parseStringToInteger(infoClienteSalida.getTablaClienteSalida_CONSUMOFACTURADO()) + parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim());
                    infoRegistroSalida.settablaRegistroSalida_lecturatomada("" + LecturatomadaNueva);
                    infoRegistroSalida.settablaRegistroSalida_intentos("1");
                    infoRegistroSalida.settablaRegistroSalida_leido("3");
                    infoRegistroSalida.settablaRegistroSalida_fechalectura(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION());
                    infoRegistroSalida.settablaRegistroSalida_horalectura(infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
                    infoRegistroSalida.settablaRegistroSalida_informe("RECUPERADO DE LA MOVIL GSS");

                    if (!infoRegistroSalida.escribir_TablaRegistroSalida(posReparar)) {//repara registrador
                        // No se escribio: no se mueve ningun apuntador y la memoria vuelve a lo que hay en disco.
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|[MenuDeLiquidacion]repararRegistrador()|No se pudo recuperar el registrador en " + posReparar);
                        ArchivosCorruptos = 1;
                        return 0;
                    }
                    VariablesGlobales.pos_registrador = posReparar;
                    infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.pos_registrador);
                    ArchivosCorruptos = 0;
                    return 1;
                } else {
                    ArchivosCorruptos = 1;
                    String[] time = getTimeError().split("\\|");
                    utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|" + Ciclo.substring(0, 3) + "|" + infoClienteEntrada.gettablaEntradaClientes_mes() + "|" + infoClienteEntrada.gettablaEntradaClientes_anio() + "|" +
                            serialPDA + "|" + "[MenuDeLiquidacion]leerInformacionUsuario()|" + "Alerta archivos corruptos\n" + "El Codigo de Cuenta son Diferentes-\n" + "Verificar Archivos de Entrada.\n" + "infoClienteEntrada.cuenta: " +
                            infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "\n " + "infoClienteSalida.cuente: " + infoClienteSalida.gettablaClienteSalida_CUENTA() +
                            "\n " + "medidorSalida.cuenta: " + medidorSalida.gettablaContadorSalida_CUENTA() + "\n " + "infoRegistroSalida.cuenta: "
                            + infoRegistroSalida.gettablaRegistroSalida_CUENTA() + "\n " + "infoRegistroEntrada.cuenta: " + infoRegistroEntrada.gettablaRegistroDeEntrada_CUENTA() + "|" + time[0] + "|" + time[1] + "|");
                    if (ValidandoNoEnv == 0) {
                        mensajeT("Alerta archivos corruptos\n" + "El Codigo de Cuenta son Diferentes-\n" + "Verificar Archivos de Entrada.\n" + "infoClienteEntrada.cuenta: " +
                                infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "\n " + "infoClienteSalida.cuente: " + infoClienteSalida.gettablaClienteSalida_CUENTA() +
                                "\n " + "medidorSalida.cuenta: " + medidorSalida.gettablaContadorSalida_CUENTA() + "\n " + "infoRegistroSalida.cuenta: "
                                + infoRegistroSalida.gettablaRegistroSalida_CUENTA() + "\n " + "infoRegistroEntrada.cuenta: " + infoRegistroEntrada.gettablaRegistroDeEntrada_CUENTA(), 10000);
                    }
                    return 0;
                }
            }
        } catch (Exception ex) {
            String[] time = getTimeError().split("\\|");
            utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|" + Ciclo.substring(0, 3) + "|" + infoClienteEntrada.gettablaEntradaClientes_mes() + "|" + infoClienteEntrada.gettablaEntradaClientes_anio() + "|" +
                    serialPDA + "|" + "[MenuDeLiquidacion]repararRegistrador()|" + "Error al intentar reparar registrador: " + ex.getMessage() + "|" + time[0] + "|" + time[1] + "|");
        }
        return 0;
    }

    public int cualEsDiferente(String v1, String v2, String v3, String v4, String v5, String v6) {
        String[] valores = {v1, v2, v3, v4, v5, v6};
        HashMap<String, Integer> conteo = new HashMap<>();
        Log.e("INFO", "valores 1: " + v1 + "&& v2 " + v2 + "&& v3 " + v3 +
                "&& v4 " + v4 + " && v5 " + v5 + "&& v6 " + v6);

        for (String valor : valores) {
            conteo.put(valor, conteo.getOrDefault(valor, 0) + 1);
        }

        String valorDiferente = null;
        for (String valor : conteo.keySet()) {
            if (conteo.get(valor) == 1) {
                valorDiferente = valor;
                break;
            }
        }

        if (valorDiferente != null) {
            for (int i = 0; i < valores.length; i++) {
                if (valores[i].equals(valorDiferente)) {
                    return i;
                }
            }
        }

        return -1;
    }

    private String getTimeError() {
        try {
            Calendar cal = new GregorianCalendar();
            Date date = cal.getTime();
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd");
            String formatteDate = df.format(date);

            Date dt = new Date();
            SimpleDateFormat hf = new SimpleDateFormat("HH:mm:ss");
            String formatteHour = hf.format(dt.getTime());

            return formatteDate + "|" + formatteHour;
        } catch (Exception e) {
            utils.Log(logfile, infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "|" + Ciclo.substring(0, 3) + "|" + infoClienteEntrada.gettablaEntradaClientes_mes() + "|" + infoClienteEntrada.gettablaEntradaClientes_anio() + "|" +
                    serialPDA + "|" + "[MenuDeLiquidacion]getTimeError()|" + e + "|" + "2023-01-05" + "|" + "09:27:15" + "|");
            return "2023-01-05" + "|" + "09:27:15";
        }
    }

    /**
     * Ax: Obetiene informacin del cel para saber modlo y ctivar sacnners de hardawre
     */
    public void getInfoCel() { //Ax Obtiene  el modelo de TechData, para luego activar el scanner

        String s = android.os.Build.MODEL + " " + android.os.Build.PRODUCT;
        if (s.contains("PA700")) {
            usarScannerHardware = "PA700";
        }

        if (s.toUpperCase().contains("KT40Q")) {
            usarScannerHardware = "KT40Q";
        }
        //
    }

//    @Override

    public void opcionMenu(int item) { //tools

        // Con foto pendiente no se sale de la cuenta: anterior predio, buscar, utilidades, envios con consulta,
        // liquidacion automatica, mapa (navegar al siguiente) y volver.
        switch (item) {
            case 3: case 6: case 12: case 15: case 16: case 19: case 21: case 28:
                if (bloqueadoPorFotoPendiente()) return;
                break;
            default:
                break;
        }

        txtElectura.setText("");

        switch (item) {
            case 1: // Capturar Anomalía
                code.setLength(0);
                if (autorizacion()) {
                    capturarAnomaliaTerreno();
                }
                break;
            case 2: // Reimprimir Factura
                code.setLength(0);
                // nuevo metodo para reimprimir la factura sin que tenga que ir a a la opcion ir ultima cuenta leida
                abrirArchivosDeFacturacion();

                alterno = VariablesGlobales.registroactual;
                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("") && infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("") && infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim().equals("")) {
                    VariablesGlobales.registroactual = variables.ultimoregistro;
                }//1117493705

                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("") && (!infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("") || !infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim().equals(""))) {
                    rebuildData();
                } else {
                    leerInformacionUsuario(1);
                    visualizarInformacionCliente(0);
                    if (infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim().equals("IC") || infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim().equals("MC")) {
                        mensajeT("Cuenta macromedida: no se genera liquidación ni factura.", msgLargo);
                    } else {
                        // Si la cuenta en pantalla no estaba leida, arriba se paso al ultimo cliente leido (alterno guarda el original).
                        String avisoReimpresion = VariablesGlobales.registroactual != alterno
                                ? "La cuenta en pantalla no está leída. Se lo llevó al último cliente leído." : null;
                        MostrarAlertDialog("Reimprimir la factura", "Sale una copia igual a la factura impresa de este cliente:", "reimpresiondefactura",
                                "Cancelar", "Reimprimir factura", cuerpoDialogoCliente(avisoReimpresion, "Sale una copia igual a la factura impresa de este cliente:"));
                    }
                }
                break;
            case 3: // Anterior Predio
                code.setLength(0);
                visualizarPredioLeido();
                break;
            case 4: // Capturar Novedad Lect
                code.setLength(0);
                mensajeNovedad = "CUENTA NUEVA";
                adicionarNovedad(1, 0);
                break;
            case 5: // Modificar Nro Digitos
                cambiodigitos();
                break;
            case 6: // Buscar Cliente
                code.setLength(0);
                ejecutarBusquedaCliente();
                break;
            case 7: // Des/Habilitar Impresora
                code.setLength(0);
                if (!conn) break;

                abrirArchivosDeFacturacion();

                if (VariablesGlobales.habilitadaimpresora == 0) { //Ax: puede que solo se haya deshabilitado

                    String conectadoa = "";

                    ImpresoraStatusMsg("Impresora habilitada ?");
                    VariablesGlobales.habilitadaimpresora = 1;
                    if (EsImpresora521 == 1)
                        pintarImpresora(R.drawable.impresora_ok521);//.impresora_ok);
                    else
                        pintarImpresora(R.drawable.impresora_ok420);//.impresora_ok);
                } else { //Ax: solo la deshabilito
                    ImpresoraStatusMsg("Impresora Deshabilitada! x");
                    VariablesGlobales.habilitadaimpresora = 0;
                    pintarImpresora(R.drawable.impresora_ko);
                }

                infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                visualizarInformacionCliente(0);
                cerrarArchivosFacturacion();
                break;
            case 8: // Des/Asociar Impresora
                code.setLength(0);
                if (!conn) break; //Si se esta conectado

                abrirArchivosDeFacturacion(); //Ax:?

                if (!VariablesGlobales.bDiscoveryStarted) {
                    String conectadoa = "";

                    if (VariablesGlobales.btPrintService.getState() != btPrintFile.STATE_DISCONNECTED && VariablesGlobales.btPrintService.getState() != btPrintFile.STATE_IDLE) {
                        conectadoa = utils.ReadLine(logPrint);
                    }
                    VariablesGlobales.bDiscoveryStarted = true;
                    // Lanza DeviceListActivity para ver dispositivos y escanear

                    Bundle bundlei = new Bundle();
                    bundlei.putString("conectadoa", conectadoa);
                    Intent serverIntent = new Intent(this, DeviceListActivity.class);
                    serverIntent.putExtras(bundlei);

                    startActivityForResult(serverIntent, VariablesGlobales.REQUEST_CONNECT_DEVICE);
                }

                infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                visualizarInformacionCliente(0);
                cerrarArchivosFacturacion();
                break;
            case 9: // Configurar Preimpreso Fact
                code.setLength(0);
                Bundle bundlei = new Bundle();
                bundlei.putString("directorioactual", VariablesGlobales.directorioactual);
                bundlei.putInt("indicador", sinBarSence);
                bundlei.putInt("indicadorModeloImpresora", EsImpresora521);
                Intent i = new Intent(this, ModuloConfigFormatoImpresion.class);
                i.putExtras(bundlei);
                startActivityForResult(i, CONFIGFORMATIMP_REQUEST_CODE);
                break;
            case 10: // Estadistica Del Proceso
                try {
                    code.setLength(0);
                    Bundle bundle2 = new Bundle();
                    bundle2.putString("aforador", lector);
                    bundle2.putString("directorioActual", VariablesGlobales.directorioactual);
                    bundle2.putString("nombrePredio", variables.getNombrepredio());
                    bundle2.putString("terminal", terminal);
                    Intent intent = new Intent(this, ResumenEstadistico.class);
                    intent.putExtras(bundle2);
                    startActivity(intent);
                } catch (Exception e) {
                    mensajeT("Error al iniciar actividad de Resumen Estadistico" + e.getMessage(), msgLargo);
                }
                break;
            case 11: // Tomar Foto
                code.setLength(0);
                capturaImagenFotografica();
                break;
            case 12: // Utilidades
                try {
                    code.setLength(0);
                    Intent myIntent = new Intent(this, FechayHora.class);
                    startActivity(myIntent);
                } catch (Exception ex) {
                    mensajeT("Error al iniciar actividad de Utilidades" + ex.getMessage(), msgLargo);
                }
                break;
            case 13: // Enviar Facturacion Gprs
                code.setLength(0);
                if (procesandoenvioenHilos == 0) {
                    Bundle bundlex = new Bundle();
                    bundlex.putString("directorioactual", VariablesGlobales.directorioactual);
                    bundlex.putString("serial", serialPDA);
                    Intent it = new Intent(this, ModuloConsultaNoEnviados.class);
                    it.putExtras(bundlex);
                    startActivityForResult(it, CONSULTNONVIADS_REQUEST_CODE);
                } else {
                    mensajeT("El sistema esta en proceso de envio de datos por HILOS al servidor,\n No se permite realizar este proceso", msgMedio);
                }
                break;
            case 14: // Procesar Reenvio Gprs
                code.setLength(0);
                File Archivo1 = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOSGPRS.SDA");
                File Archivo2 = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA");
                if (procesandoenvioenHilos == 0) {
                    if (Archivo1.exists() || Archivo2.exists()) {
                        //ojo con esto esta funcionando mal
                        if (Archivo1.length() == 0) Archivo1.delete();
                        if (Archivo2.length() == 0) Archivo2.delete();

                        mensajeT("Aun hay archivos por enviar de EnviosGPRS, \n intente enviarlos primero", msgLargo);
                    } else {
                        File ArchivoBK = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/BKENVIOSGPRS.SDA");

                        if (ArchivoBK.exists()) {
                            try {
                                if (utils.CrearCopia(ArchivoBK.getAbsolutePath(), Archivo1.getAbsolutePath())) {
                                    if (ArchivoBK.delete()) {
                                        envioFacturacionHilos(); //Ax: nuevo, se envia de una para evitar posibles errores
                                        mensajeT("Se da comienzo al reenvio de informacion", msgLargo);
                                    } else {
                                        if (ArchivoBK.exists()) Archivo1.delete();
                                        mensajeT("Error en la copia, intente de nuevo", msgLargo);
                                    }  //utils.ModificarArchivo(ArchivoBK.getAbsolutePath(), Archivo1.getAbsolutePath(), "M", 293, 294);//Ax: ya no se usa, no se deben enviar M's en esta reconstruccion, el ws verifica si ya existe
                                } else {
                                    mensajeT("Error al crear Copia", msgLargo);
                                }
                            } catch (Exception ex) {
                                mensajeT("Error no se pudo hacer copia de Backup... " + ex, msgLargo);
                            }
                        } else
                            mensajeT("No existe BKEnviosGPRS para realizar este proceso", msgLargo);
                    }
                } else {
                    mensajeT("El sistema esta en proceso de envio de datos por HILOS al servidor,\n No se permite realizar este proceso", msgMedio);
                }
                break;
            case 15: // Evaluar Noenviadas Gprs
                code.setLength(0);
                // Envio por API: ENVIOSGPRS.SDA queda siempre completo como respaldo, asi que la validacion vieja
                // por archivos siempre decia "Aun existen registros sin enviar". Aqui se compara contra la BD.
                if (ConfigSync.modoRest(this)) {
                    evaluarEnviosApi();
                    break;
                }
                androidx.appcompat.app.AlertDialog.Builder builder2 = DialogosLectura.builder(this);
                builder2.setTitle("Evaluar envíos");
                builder2.setMessage("¿Revisa si todas sus lecturas fueron enviadas al servidor?");

                builder2.setNegativeButton("Cancelar", null); // igual que tocar fuera: solo cierra
                builder2.setPositiveButton("Evaluar", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        myThread.interrupt();
                        ColaImpresion.esperarVacia(3000); // no cortar una factura en curso (< 5 s de ANR)
                        VariablesGlobales.btPrintService.stop();
                        mensajeAdm(MenuDeLiquidacion.this); // No enviados
                        metodo = "ValidarNoEnviados";
                        msgAdmon = "Validando registros no enviados";
                        TaskHelper.execute(new AsyncCallWS(), metodo);
                    }
                });
                builder2.show();                // fin del proceso de reimpresion
                limpiarMedidores();
                break;

            case 28: // Cerrar automático: una causal para todas las cuentas sin leer
                code.setLength(0);
                cerrarAutomatico();
                break;
            case 16: // Liquidación Automática
                code.setLength(0);
                MostrarAlertDialog("Liquidación automática", "¿Cómo inicia el proceso?\n\nLa automática toma el primero que encuentre de estos archivos:\n1. RESUMEN_ENVIOSGPRS.TXT\n2. RESUMEN_REGISTRO.TXT\n3. RESUMEN_TABLADB.TXT", "liquidacionautomatica");
                break;
            case 17: // Enviar Fotos
                code.setLength(0);
                if (procesandoenvioenHilos == 0) {
                    EnviarFotos();
                    //aqui enviar fotos
                } else {
                    mensajeT("El sistema esta en proceso de envio de datos por HILOS al servidor,\n No se permite realizar este proceso", msgMedio);
                }
                break;
            case 18: // Activar Wifi
                code.setLength(0);
                try {
                    WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);

                    if (wifiManager.isWifiEnabled()) {
                        wifiManager.setWifiEnabled(false);
                        Toast.makeText(getApplicationContext(), "Se ha Apagado el WIFI (X)", Toast.LENGTH_SHORT).show();
                    } else {
                        wifiManager.setWifiEnabled(true);
                        Toast.makeText(getApplicationContext(), "Se ha ENCENDIDO el WIFI (✓)", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception ex) {
                    mensajeT("Error al Activar WIFI \n" + ex.getMessage(), msgLargo);
                }
                break;
            case 19: // Mapa 5970916
                code.setLength(0);
                String latDest = infoClienteEntrada.gettablaEntradaClientes_cordenaday().trim();
                String lonDest = infoClienteEntrada.gettablaEntradaClientes_cordenadax().trim();

                if (!latDest.isEmpty() && !lonDest.isEmpty()) {
                    try {
                        double lat = Double.parseDouble(latDest);
                        double lon = Double.parseDouble(lonDest);
                        // Lanza Waze → Maps → MapsActivity (fallback automático)
                        NavigationHelper.navigateTo(this, lat, lon);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Las coordenadas de esta cuenta son inválidas.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Esta cuenta no tiene coordenadas registradas.", Toast.LENGTH_SHORT).show();
                }
                break;
            case 20: // envio registros
                code.setLength(0);
//
//
//                builder3.setPositiveButton("Si", new DialogInterface.OnClickListener() {
                break;
            case 21: // Volver
                code.setLength(0);
                try {
                    if (myThread.isAlive()) {
                        myThread.interrupt();
                    }
                } catch (Exception ex) {
                    salirse = true;
                }
                finish();
                break;
            case 22: // Habilitar / deshabilitar OCR solo para la cuenta en pantalla
                code.setLength(0);
                alternarOcrCuentaActual();
                break;
            case 23: // Iniciar / cerrar contenedor (banco de medidores)
                code.setLength(0);
                alternarContenedor();
                break;
            case 24: // Nota de factura retenida (soporte de no entrega)
                code.setLength(0);
                generarNotaRetenida();
                break;
            case 25: // Novedad: medidor encontrado (con foto y posicion)
                code.setLength(0);
                registrarNovedadMedidor();
                break;
            case 26: // Bandeja de mensajes de la oficina (lo mismo que tocar el icono de chat)
                code.setLength(0);
                abrirBandeja();
                break;
            case 27: // Mensaje del tecnico a su supervisor
                code.setLength(0);
                escribirAOficina();
                break;
        }
    }

    private boolean ocrHabilitadoEnCuentaActual() {
        String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta() == null ? "" : infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        return !cuenta.isEmpty() && cuenta.equals(cuentaConOcr);
    }

    /** Enciende el OCR para la cuenta en pantalla y abre la camara de lectura; si ya estaba encendido, lo apaga. */
    private void alternarOcrCuentaActual() {
        String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta() == null ? "" : infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        if (cuenta.isEmpty()) {
            mensajeT("No hay cuenta en pantalla", msgCorto);
            return;
        }
        if (cuenta.equals(cuentaConOcr)) {
            cuentaConOcr = "";
            mensajeT("OCR deshabilitado: la camara toma foto normal", msgCorto);
            return;
        }
        cuentaConOcr = cuenta;
        escribeResumenTiempo(cuenta + ";OCR habilitado por el tecnico");
        mensajeT("OCR habilitado para la cuenta " + cuenta, msgCorto);
        capturaImagenFotografica();
    }

    public void cambiodigitos() {
        try {
            code.setLength(0);
            VariablesGlobales.datodebusqueda = "";

            Bundle bundle = new Bundle();

            bundle.putString("DIRECTORIOACTUAL", "" + VariablesGlobales.getDirectorioactual());
            bundle.putInt("NUMEROREGISTROACTUAL", VariablesGlobales.getRegistroactual());

            Intent di = new Intent(MenuDeLiquidacion.this, ModuloCambioDigitos.class);
            di.putExtras(bundle);
            startActivityForResult(di, CAMBIODIGITOS_REQUEST_CODE);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]cambiodigitos: " + e.getMessage());
        }
    }

    public void rebuildData() {
        try {
            limpiarMedidores();
            if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("")) {
                //Clientes Salida
                infoClienteSalida.settablaClienteSalida_LECTOR(String.format("%1$10s", lector));
                infoClienteSalida.settablaClienteSalida_TERMINAL(String.format("%1$15s", terminal));
                infoClienteSalida.settablaClienteSalida_IMPRESORA(String.format("%1$15s", impresora));
                infoClienteSalida.settablaClienteSalida_INDFACTURACION("L");
                infoClienteSalida.settablaClienteSalida_fechavence(infoClienteEntrada.gettablaEntradaClientes_fechavence()); //[enerca] se añade
                infoClienteSalida.settablaClienteSalida_fechacorte(infoClienteEntrada.gettablaEntradaClientes_fechacorte()); //[enerca] se añade
                infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
                infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
                infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
                //Medidor Salida
                medidorSalida.settablaContadorSalida_Fechalectura(variables.amd);
                medidorSalida.settablaContadorSalida_HORALECTURA(variables.hm);
                medidorSalida.settablaContadorSalida_ESTADOCRITICA(infoRegistroSalida.gettablaRegistroSalida_LEIDO());
                medidorSalida.settablaContadorSalida_ULTIMOMEDIDORLEIDO("0");

                double t2 = (Double.parseDouble(variables.hm.substring(0, 2)) * 3600 + Double.parseDouble(variables.hm.substring(2, 4)) * 60 + Double.parseDouble(variables.hm.substring(4, 6)));

                if (variables.ultimotiempo == 1) {
                    medidorSalida.settablaContadorSalida_TIEMPO(parseStringToInteger((("40") + "").trim()) + "");
                    variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Escribio 40 aqui  7;" + getPhoneDate() + "-" + getPhoneHour();
                    escribeResumenTiempo(variableResumenLiquidacion + " " + "Ecbribio en tiempo inicial 40 aqui 7|" + VariablesGlobales.registroactual);
                } else if (variables.ultimotiempo > t2) {
                    medidorSalida.settablaContadorSalida_TIEMPO(parseStringToInteger(((variables.ultimotiempo - t2) + "").trim()) + "");
                } else {
                    medidorSalida.settablaContadorSalida_TIEMPO(parseStringToInteger(((t2 - variables.ultimotiempo) + "").trim()) + "");
                }
                medidorSalida.escribir_TablaContadorSalida(variables.contadoractual);
            }
            procesarLectura2();//Reimpresion
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]rebuildData: " + ex.getMessage());
        }
    }

//    @Override
//        // Handle action bar item clicks here. The action bar will // automatically handle clicks on the Home/Up button, so long // as you specify a parent activity in AndroidManifest.xml.
//
//            case R.id.capturar_anomalia:
//
//
//            case R.id.reimprimir_factura:
//
//                // nuevo metodo para reimprimir la factura sin que tenga que ir a a la opcion ir ultima cuenta leida
//
//                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals(""))
//
//
//
//            case R.id.anterior_predio_leido: // ultimo predio leido
//         /*   case R.id.capturar_comentario:
//                // incluir comentarios
//
//
//
//
//
//
//                } else
//                break;*/
//            case R.id.capturar_novedad_lect:
//            case R.id.modificar_nro_digitos:
//                // proceso de cambio de digitos
//
//
//
//
//
//
//            case R.id.buscar_cliente:    // realizar la busqueda del cliente
//            case R.id.habilitar_impresora:// Ax: solo la deshabilita o habilita, si no esta conectada trata de conectarse
//
//
//
//
//
//
//                } else { //Ax: solo la deshabilito
//
//
//            case R.id.cambiar_impresora: //Ax: antes puerto_comunicacion  //Ax: todo
//
//
//
//
//
//                    // Lanza DeviceListActivity para ver dispositivos y escanear
//
//
//
////            case R.id.ejecurar_impresion_lote:     ENERCA NO
////
////                // Impresion en Lotes
////                VariablesGlobales.rangoinicialimpresion = 0;
////                VariablesGlobales.rangofinalimpresion = 0;
////                VariablesGlobales.imprimirSoloPostal = 0;
////
////                bundle = new Bundle();
////                bundle.putInt("TOTALCLIENTES", infoClienteEntrada.getTotal_TablaEntradaClientes());
////                bundle.putString("DIRECTORIOACTUAL", VariablesGlobales.directorioactual);
////
////                Intent intent_ModuloSeleccionLote = new Intent(this, ModuloSeleccionLote.class);
////                intent_ModuloSeleccionLote.putExtras(bundle);
////
////                startActivityForResult(intent_ModuloSeleccionLote, SELECCIONDELOTE_REQUEST_CODE);
////                break;
//            case R.id.configurar_preImpreso_fact:  //Configuracion lineas de impresion
//
//
//            case R.id.estadistica_proceso:
//
//
//            //case R.id.ayuda_ubicacion_GPS: //[enerca] No mandan coordenadas se deshabilita
//
//            case R.id.utilidades:
//            case R.id.enviar_facturacion_gprs:
//                //validar conexion y mandar registros en recamara
//
//
////            case R.id.mensajes:   //Ax: se une con la dfe abajo //ENERCA NO
////                //mensajeT("FUNCION INHABILITADA");
////                Bundle bundlex = new Bundle();
////                bundlex.putString("operario", lector);
////                bundlex.putString("url", URL);
////                bundlex.putString("pagws", paginaWs);
////                Intent it = new Intent(this, Insertar.class);
////                it.putExtras(bundlex);
////                startActivityForResult(it, CHATINSETAR_REQUEST_CODE);
////                break;
//
//            case R.id.procesar_reenvio_gprs: //Ax: copia backup y lo convierte en enviogprs //788
//
////ojo con esto esta funcionando mal
//
//
//
//
//                                }  //utils.ModificarArchivo(ArchivoBK.getAbsolutePath(), Archivo1.getAbsolutePath(), "M", 293, 294);//Ax: ya no se usa, no se deben enviar M's en esta reconstruccion, el ws verifica si ya existe
//                    } else
//
//            case R.id.evaluar_noEnviadas_gprs: //EVALUAR NO ENVIADAS GRPS //7811
//
//
//
//                builder2.setPositiveButton("Si", new DialogInterface.OnClickListener() {
//
////            case R.id.censo_Por_Supervision: //CENSO POR SUPERVISION
////                if (nivelOperador.equals("S") && nombreRuta().contains("99999"))
////                    CensoSupervisor();
////                break;
//
////            case R.id.documento_Certificado: //DOCUMENTO CERTIFICADO   ENERCA NO
////
////                if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E") || (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("P"))) {
////                    ejecutarCertificacion(0);
////                } else {
////                    mensajeT("Este proceso es solo para Entregas Certificadas", msgMedio);
////                }
////                break;
//
//            case R.id.liquidacion_automatica:
//
//
////            case R.id.certificar_Postal: //CERTIFICAR POSTAL
////
////                if (VariablesGlobales.tipoDeRuta.trim().equals("E") || VariablesGlobales.tipoDeRuta.trim().equals("F")) {
////
////                    if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("P")) {
////                        ejecutarCertificacion(0);
////                    } else {
////                        mensajeT("Este proceso es solo para Entregas Certificadas", msgMedio);
////                    }
////                } else {
////                    mensajeT("La cuenta no es Postal..", msgMedio);
////                }
////                break;
//
//            //nuevo para enviar las fotos
//            case R.id.enviar_fotos:
//
//                    //aqui enviar fotos
//
//            case R.id.Activar_WIFI:
//
//
//
//
//            //nuevo para mostrar el mapa
//            case R.id.mapa:
//                //  aqui
//            case R.id.volver:
//
//            case R.id.tomar_foto:

    private void GuardarBackup() {
        try {
            File fileName;
            if (!variables.removableStoragePath.equals("") && new File(variables.removableStoragePath).isDirectory()) {
                fileName = new File(variables.removableStoragePath + "/BACKUPLECTURAS" + nombreBackup + ".SDA");
            } else {
                fileName = new File(VariablesGlobales.directorioBackUp + "/BACKUPLECTURAS" + nombreBackup + ".SDA");
            }

            if (!fileName.exists()) {
                fileName.createNewFile();
            }
            // Se agrega el registro al respaldo sin cerrar/reabrir REGISTRO.SDA: antes se cerraba, se abria el
            // respaldo indexandolo entero, se escribia y se reabria REGISTRO.SDA indexandolo otra vez.
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";GuardarBackup;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + " " + "GuardarBackup: Posicion Actual|" + VariablesGlobales.registroactual);
            if (!infoRegistroSalida.anexarCopia_TablaRegistroSalida(fileName)) {
                utils.Log(logfile, "[MenuDeLiquidacion]GuardarBackup: no se pudo anexar a " + fileName.getAbsolutePath());
            }

            // Mismo estado final que antes: REGISTRO.SDA abierto.
            String registroSda = VariablesGlobales.directorioactual + "/DATOSDESALIDA/REGISTRO.SDA";
            if (!infoRegistroSalida.estaAbierto_TablaRegistroSalida()
                    || !registroSda.equals(infoRegistroSalida.getArchivo_TablaRegistroSalida())) {
                infoRegistroSalida.setArchivo_TablaRegistroSalida(registroSda);
                infoRegistroSalida.abrir_TablaRegistroSalida(registroSda);
            }
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]GuardarBackup: " + ex.getMessage());
        }
    }

    /**
     * Ax. depende de los parametros inicia el envio de Aforos,Certificado,etc.
     *
     * @param aforos:      true indica si se debe hacer el proceso de creacion de archivos y envio de aforos
     * @param novedades:   true indica si se debe hacer el proceso de creacion de archivos y envio
     * @param certificado: true indica si se debe hacer el proceso de creacion de archivos y envio
     * @param censo:       true indica si se debe hacer el proceso de creacion de archivos y envio
     * @param cuentas:     true indica si se debe hacer el proceso de creacion de archivos y envio
     */
    public void envioHilos_CertPostal_Censo_Aforos_Novedades(boolean aforos, boolean novedades, boolean certificado, boolean censo, boolean cuentas) {
        // Bloque E: en modo API no se suben por SOAP. El servidor solo los guardaba como archivo (no los procesa:
        // aforos nunca se envía y novedades es de Caqueta); CERTIFICADOS, AUDITORIASUPERVISOR y CUENTASGPS.SDA
        // viajan completos en Enviar Datos (rutas/cierre), y la ubicación de cada lectura ya va en la liquidación.
        if (ConfigSync.modoRest(this)) return;

        Archivos_CPCAN = new String[]{"", "", "", "", ""};
        int cont = 0;

        if (aforos) {
            String in = VariablesGlobales.directorioactual + "/DATOSDESALIDA/AFOROS.SDA";
            String out = VariablesGlobales.directorioactual + "/DATOSDESALIDA/AFOROS" + serialPDA + ".SDA";

            if (Enviar_CertPostal_Censo_Aforos_Novedades_1(in, out, 98, 99)) {
                Archivos_CPCAN[0] = out;
                cont++;
            }
        }

        if (novedades) {
            String in = VariablesGlobales.directorioactual + "/DATOSDESALIDA/NOVEDADES.SDA";
            String out = VariablesGlobales.directorioactual + "/DATOSDESALIDA/NOVEDADES" + serialPDA + ".SDA";
            if (Enviar_CertPostal_Censo_Aforos_Novedades_1(in, out, 180, 181)) {
                Archivos_CPCAN[1] = out;
                cont++;
            }
        }

        if (certificado) {
            String in = VariablesGlobales.directorioactual + "/DATOSDESALIDA/CERTIFICADOS.SDA";
            String out = VariablesGlobales.directorioactual + "/DATOSDESALIDA/CERTIFICADOS" + serialPDA + ".SDA";
            if (Enviar_CertPostal_Censo_Aforos_Novedades_1(in, out, 234, 236)) {
                Archivos_CPCAN[2] = out;
                cont++;
            }
        }

        if (censo) {
            String in = VariablesGlobales.directorioactual + "/DATOSDESALIDA/AUDITORIASUPERVISOR.SDA";
            String out = VariablesGlobales.directorioactual + "/DATOSDESALIDA/AUDITORIASUPERVISOR" + serialPDA + ".SDA";
            if (Enviar_CertPostal_Censo_Aforos_Novedades_1(in, out, 274, 276)) {
                Archivos_CPCAN[3] = out;
                cont++;
            }
        }

        if (cuentas) {
            String in = VariablesGlobales.directorioactual + "/DATOSDESALIDA/CUENTASGPS.SDA";
            String out = VariablesGlobales.directorioactual + "/DATOSDESALIDA/CUENTASGPS" + serialPDA + ".SDA";
            if (Enviar_CertPostal_Censo_Aforos_Novedades_1(in, out, 350, 351)) {
                Archivos_CPCAN[4] = out;
                cont++;
            }
        }

        if (cont < 1) {
            if (procesandoenvioenHilos_CPCAN == 1) {
                //se comenta por peticion del cliente  mensajeT("No hay archivos por enviar, envio ocupado", msgCorto);
            } else {
                //se comenta por peticion del cliente   mensajeT("No hay archivos por enviar", msgCorto);
            }
            Archivos_CPCAN = null;
            return;
        }

        if (comprobarconexiones(true)) {
            if (procesandoenvioenHilos_chat) {
                contadorChat = 0;
                taskChat.cancel(true);
            }
            procesandoenvioenHilos_CPCAN = 1;
            metodo = "ENVIOCERTPOSTLCENSOAFORONOVEDADS"; //Ax: esta parte de la facturacion en hilos es manejeda en una tarea paralela
            TaskHelper.execute(new AsyncCallWS(), metodo);
        }
    }

    public boolean comprobarconexiones(boolean mostrarmsg) {
        if (conexionGPRSActiva == 0 || procesandoenvioenHilos_CPCAN == 1 || procesandoenvioenHilos == 1 || banderaWsOcupado) {
            if (!mostrarmsg) return false;

            return false;
        }
        return true;
    }

    /**
     * //---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
     * Ax: Se procede a leer el archivo (uno a la vez) solicitado Censo supervisor o Aforos o Certificacion Postal o Novedades...luego se verifican cuales lineas no se han enviado y se crea una copia que sera comprimida y enviada al server
     *
     * @param ArchivoEntrada :archivo original del cual se creará una copia para enviar al server
     * @param ArchivoEnviado :archivo copiado con serial el cual se enviará al server
     * @param desde          : posicion inicial del campo que in-dica si el registro fue enviado o no.
     * @param hasta          : posicion final del campo que indica si el registro fue enviado o no.
     */
    private boolean Enviar_CertPostal_Censo_Aforos_Novedades_1(String ArchivoEntrada, String ArchivoEnviado, int desde, int hasta) {//Ax: este metodo se cambio por la clase 'generica' lee-> crea-> sobreescribe-> envia-> sobreescribe-> borra

        try {
            Generica gen = new Generica();
            gen.setOriginalFile(ArchivoEntrada);
            gen.setNuevoFile(ArchivoEnviado);
            gen.desde = desde; //Posicion inicial del campo "enviado" para buscar caractter que define envio
            gen.hasta = hasta; //Posicion fin del campo "enviado"...
            String msg;

            if (ArchivoEntrada.toLowerCase().contains("aforos") || ArchivoEntrada.toLowerCase().contains("novedades") || ArchivoEntrada.toLowerCase().contains("cuentas")) {//Ax: los archivos son novedades o aforos deben tener en ese campo '_' lo que indica que no han sido enviados, lo otros tienen 'NO' o 'EE'
                msg = gen.WriteFileByPos("X", "_", true); //Busca 'X' y sobreescribe '_' y crea archivo por enviar. '_' es estado temporal enviando...
            } else {
                msg = gen.WriteFileByPos("NO", "EE", true); //Busca 'No' y sobreescribe 'EE' y crea archivo por enviar. EE es estado temporal enviando...
            }
            if (msg == null) return false;

            if (msg.equals("1")) {
                return true; //Se creo y puede enviar
            } else {
                if (gen.nuevoFile.length() < 4) {
                    gen.nuevoFile.delete();//Ax: revisar, a veces no se borra
                }

                if (!msg.equals("")) {
                    utils.Log(logfile, "Falla en la clase generica " + msg); //Escribir algun error en log
                }
                procesandoenvioenHilos_CPCAN = 0;
            }
        } catch (Exception ex) {
            mensajeT("Problemas al crear archivo" + ArchivoEnviado, msgLargo);
            utils.Log(logfile, "Enviar_CertPostal_Censo_Aforos_Novedades_1; " + ex.getMessage());
            procesandoenvioenHilos_CPCAN = 0;
        }
        return false;
    }

    //Parte 2 llamada desde la tarea asincrona
    private String Enviar_CertPostal_Censo_Aforos_Novedades_2() {//Ax: Envio al Ws

        try {
            String ciclo0 = String.format("%1$4s", Ciclo).replace(" ", "0");
            ArrayList filestoZip = new ArrayList();

            for (String doc : Archivos_CPCAN) {
                if (!doc.equals("")) {
                    File fdoc = new File(doc);
                    filestoZip.add(fdoc);
                }
            }

            File nombreZipPorCrear;
            nombreZipPorCrear = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/" + "Tpl" + (Municipio + Seccion + Division) + ".zip");

            String resp = EnviarArchivo((rutaAdministrador + "CIC" + ciclo0), nombreZipPorCrear, filestoZip, trama, false); //Aqui se va a otro metodo que llama varios metodos del WS

            nombreZipPorCrear.delete();

            for (String doc : Archivos_CPCAN) {
                if (!doc.equals("")) {
                    File fdoc = new File(doc);
                    fdoc.delete();
                }
            }

            if (!resp.equals("ok")) { //Si hubo fallo...
                utils.Log(logfile, "[Enviar_CertPostal_Censo_Aforos_Novedades_2].:" + resp);
            }

            metodo = "ENVIOCERTPOSTLCENSOAFORONOVEDADS"; //esto se hace para que en el onpostejecute valla a esta que fue la inicial

            return resp;
        } catch (Exception ex) {
            utils.Log(logfile, "Enviar_CertPostal_Censo_Aforos_Novedades_2; " + ex.getMessage());
            procesandoenvioenHilos_CPCAN = 0;
            Archivos_CPCAN = null;
        }
        return "";
    }

    private void Enviar_CertPostal_Censo_Aforos_Novedades_3() {//Ax: Solo si envio exitoso, se procede a sobreescribir el original y borrar envio

        Generica gen = new Generica();
        String temp = "";

        try {
            for (String doc : Archivos_CPCAN) {
                if (doc.equals("")) continue;

                int desde = 0;
                int hasta = 0;

                if (doc.toLowerCase().contains("aforos")) {
                    desde = 98;
                    hasta = 99;
                    temp += " Aforos.\n ";
                } else if (doc.toLowerCase().contains("novedades")) {
                    desde = 180;
                    hasta = 181;
                    temp += " Novedades.\n ";
                } else if (doc.toLowerCase().contains("certificado")) {
                    desde = 234;
                    hasta = 236;
                    temp += " Certificados.\n ";
                } else if (doc.toLowerCase().contains("auditoriasupervisor")) {
                    desde = 274;
                    hasta = 276;
                    temp += " Auditoria Supervisor.\n ";
                } else if (doc.toLowerCase().contains("cuentas")) {
                    desde = 350;
                    hasta = 351;
                    temp += " cuentasGPS.\n ";
                } else {
                    continue;
                }
                //se comenta por peticion del cliente    mensajeT("Se realizo Envio:\n" + temp, msgCorto);

                gen.setOriginalFile(doc.replace(serialPDA, ""));
                gen.setNuevoFile(doc);
                gen.desde = desde;
                gen.hasta = hasta;
                String msg;

                if (doc.toLowerCase().contains("aforos") || doc.toLowerCase().contains("novedades") || doc.toLowerCase().contains("cuentas")) {//Ax: los archivos son novedades o aforos deben ntener en ese campo '_' lo que indica que no han sido enviados, lo otros tienen NO o EE
                    msg = gen.WriteFileByPos("_", "Y", false); //Busca '_' y sobreescribe 'Y' y No crea archivo por enviar
                } else {
                    msg = gen.WriteFileByPos("EE", "SI", false); //Busca 'EE' y sobreescribe 'SI' y No crea archivo por enviar
                }

                if (gen.nuevoFile.exists()) {//Si se creo copia o existe archivo, se procede a borrar
                    gen.nuevoFile.delete();
                }

                if (msg != null && !msg.equals("1")) {
                    utils.Log(logfile, "Enviar_CertPostal_Censo_Aforos_Novedades_3:. " + msg); //Escribir algun error en log
                }
            }
        } catch (Exception ex) {
            //se comenta por peticion del cliente     mensajeT("Problemas al sobreescribir" + gen.getOriginalFile(), msgLargo);
            utils.Log(logfile, "Enviar_CertPostal_Censo_Aforos_Novedades_3; " + gen.getOriginalFile() + " ; " + ex.getMessage());
        }
        procesandoenvioenHilos_CPCAN = 0;
        Archivos_CPCAN = null;
    }

    //validar lo leido contra el backup de enviados y si no esta ahi reproducir dicho registro
    private String ValidarNoEnviados() {
        try {
            Log.e("INFO", "entra a ValidarNoEnviados1");
            String msg = "";
            File Archivo1 = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOSGPRS.SDA");

            if (Archivo1.exists()) {
                Log.e("INFO", "length: " + Archivo1.length());
                if (Archivo1.length() == 0) {
                    Archivo1.delete();
                } else {
                    cerrarDialogoCarga();
                    msg = "Aun Existen Registros sin Enviar\nPor favor enviarlos antes de esta verificacion\n"
                            + VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOSGPRS.SDA";
                    return msg;
                }
            }

            File Archivo2 = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA");

            if (Archivo2.exists()) {
                cerrarDialogoCarga();
                msg = "Aun Existen Registros sin Enviar\nPor favor enviarlos antes de esta verificacion\n"
                        + VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA";
                return msg;
            }

            File ArchivoNoEnviadosF = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/BKENVIOSGPRS.SDA");

            if (!ArchivoNoEnviadosF.exists()) {
                try {
                    ArchivoNoEnviadosF.createNewFile();
                } catch (Exception e) {
                    cerrarDialogoCarga();
                    utils.Log(logfile, "[MenuDeLiquidacion]ValidarNoEnviados(), error Creando " + ArchivoNoEnviadosF.getAbsolutePath());
                    msg = "Error al crear BkEnviosGPRS.";
                    return msg;
                }
            }
            Noleidas = 0;
            LeidasNoenviadas = 0;
            ValidandoNoEnv = 1;

            misenvios.archivo_EnvioGPS = ArchivoNoEnviadosF.getAbsolutePath();
            limpiarMedidores();

            if (misenvios.abrir_EnvioGPS(misenvios.archivo_EnvioGPS)) {
                abrirArchivosDeFacturacion();
                int NumRegistro = VariablesGlobales.registroactual;
                int clienteGuardado = variables.clienteactual;
                int contadorGuardado = variables.contadoractual;
                CuentasProblema = "";
                try {
                VariablesGlobales.registroactual = 1;
                while (VariablesGlobales.registroactual <= infoRegistroSalida.getTotal_TablaRegistroSalida()) {
                    int leerinfo = leerInformacionUsuario(1);
                    if (leerinfo == 0) {
                        msg = "Alerta archivos corruptos\n" + "El Codigo de Cuenta son Diferentes-\n" + "Verificar Archivos de Entrada.\n" + "infoClienteEntrada.cuenta: " +
                                infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "\n " + "infoClienteSalida.cuente: " + infoClienteSalida.gettablaClienteSalida_CUENTA() +
                                "\n " + "medidorSalida.cuenta: " + medidorSalida.gettablaContadorSalida_CUENTA() + "\n " + "infoRegistroSalida.cuenta: "
                                + infoRegistroSalida.gettablaRegistroSalida_CUENTA() + "\n " + "infoRegistroEntrada.cuenta: " + infoRegistroEntrada.gettablaRegistroDeEntrada_CUENTA();
                        return msg;
                    }
                    if (!infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().trim().equals("")) {
                        //posiblemente esta lo compararemos tambien en los registros de del cliente salida que este lleno toodo sino lo reportamos que esta a medio liquidar
                        if (!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("")) {
                            //buscar en backup y procesar de nuevo
                            if (!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("F")) {
                                //esta cuenta esta diferente y se requiere imprimir
                                if (!infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("L") && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("N") && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E")) {
                                    //no hacerlo ya que si no liquido fue porque tenia razon de critica o buscar manera de indicar proceso finalizado victor LiquidarEImprimir();
                                }
                            }
                            Log.e("INFO", "ValidarNoEnviados | Cuenta: " + infoRegistroSalida.gettablaRegistroSalida_CUENTA() + " | Consecutivo: " + infoRegistroSalida.gettablaRegistroSalida_CONSECUTIVO());
                            misenvios.BuscarSecuencial_EnvioGPS(infoRegistroSalida.gettablaRegistroSalida_CUENTA(), infoRegistroSalida.gettablaRegistroSalida_NROCONTADOR(), infoRegistroSalida.gettablaRegistroSalida_CONSECUTIVO());
                            buscarcuentasgps(infoRegistroSalida.gettablaRegistroSalida_CUENTA(), infoRegistroSalida.gettablaRegistroSalida_CONSECUTIVO());
                            //.substring(0, 6
                            Log.e("INFO", "ValidarNoEnviados | encontro_EnvioGPS: " + misenvios.encontro_EnvioGPS);

                            if (misenvios.encontro_EnvioGPS == 0) {
                                LeidasNoenviadas++;
                                misenvios.Cerrar_EnvioGPS();
                                //este es el proceso de entrar a grabr la informacion en el archivo de envios ya que no se han enviado
                                nroContador1 = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador();
                                TipoEnergia1 = infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia();
                                idContador1 = infoRegistroSalida.gettablaRegistroSalida_CONSECUTIVO();
                                lecturaTomada1 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();

                                String x = String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim()).replace(" ", "0");
                                causadenolectura1 = x;

                                x = String.format("%1$1s", infoRegistroSalida.gettablaRegistroSalida_INTENTOS().trim()).replace(" ", "0");
                                intentos1 = x;

                                x = String.format("%1$10s", parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim())).replace(" ", "0");
                                lecturaModificada11 = x;

                                x = String.format("%1$10s", parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim())).replace(" ", "0");
                                lecturaModificada21 = x;

                                x = String.format("%1$1s", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim()).replace(" ", "0");
                                digitos1 = x;

                                criticaPDA1 = infoRegistroSalida.gettablaRegistroSalida_LEIDO();
                                lecturaAnterior1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior();
                                nrocontadordb = infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim();
                                TipoMedida1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida();
                                Log.e("INFO", "ValidarNoEnviados | va a entrar a guardarDatosAEnviarNuevo ");
                                guardarDatosAEnviarNuevo(nroContador1, idContador1, lecturaTomada1, causadenolectura1, nrocontadordb, lecturaModificada11, lecturaModificada21, digitos1, criticaPDA1, lecturaAnterior1, 0,TipoEnergia1);//,infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida1);

                                //abrir de nuevo el archivo enviados backup
                                misenvios.archivo_EnvioGPS = ArchivoNoEnviadosF.getAbsolutePath();
                                misenvios.abrir_EnvioGPS(misenvios.archivo_EnvioGPS);
                            }
                        } else {
                            //almacenar cuentas problema
                            CuentasProblema += infoRegistroSalida.gettablaRegistroSalida_CUENTA() + "/";
                        }
                    } else
                        Noleidas++;
                    VariablesGlobales.registroactual++;
                }
                } finally {
                    // Termine bien o no (cuenta desalineada, excepcion), se vuelve a la cuenta que estaba en pantalla.
                    // onPostExecute ("ValidarNoEnviados") la vuelve a leer y a mostrar.
                    misenvios.Cerrar_EnvioGPS();
                    VariablesGlobales.registroactual = NumRegistro;
                    variables.clienteactual = clienteGuardado;
                    variables.contadoractual = contadorGuardado;
                }
            }
            limpiarMedidores();
            msg = "VALIDACION REALIZADA";
            return msg;
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]ValidaNoEnviados|ERROR|" + e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }

    public void mensajeAdm(Activity activity) {
        dialogloading = new Dialog(activity);
        dialogloading.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialogloading.setCancelable(false);
        dialogloading.setContentView(R.layout.loading_activity);
        TextView textView = dialogloading.findViewById(R.id.txt_loadAct);
        textView.setText(msgAdmon);//"EVALUANDO ESTADISTICAS
        dialogloading.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialogloading.show();
    }

    /**
     * Cierra el aviso de "procesando" sin tumbar la app: si la pantalla ya se cerro o se volvio a crear mientras
     * corria la tarea (liquidacion automatica larga, pantalla apagada, boton atras), el dialogo ya no esta pegado
     * a ninguna ventana y dismiss() lanzaba IllegalArgumentException ("not attached to window manager").
     */
    private void cerrarDialogoCarga() {
        Dialog d = dialogloading;
        if (d == null) return;
        try {
            if (d.isShowing()) d.dismiss();
        } catch (RuntimeException e) {
            Log.w("INFO", "cerrarDialogoCarga: la pantalla ya no estaba activa: " + e.getMessage());
        }
    }

    /** La pantalla sigue viva y se le puede mostrar un dialogo (si no, show() lanza BadTokenException). */
    private boolean pantallaActiva() {
        return !isFinishing() && !isDestroyed();
    }

    public void buscarcuentasgps(String Cuenta, String indregis) {
        try {
            File fileGps = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CUENTASGPS.SDA");
            FileReader stream3 = new FileReader(fileGps);
            BufferedReader reader = new BufferedReader(stream3);
            String linea;

            while ((linea = reader.readLine()) != null) {
                linea = linea.replace(";", "|");
                String[] arr = linea.split("\\|");

                IndRegis = arr[11].trim();
                CodCuenta = arr[0].trim();
                if ((IndRegis.equals(indregis.trim())) || (CodCuenta.equals(Cuenta.trim()))) {
                    coordenadaLatitud = arr[1];
                    coordenadaLongitud = arr[2];
                    FechayHoraLectura = arr[6].trim();
                    FechaGps = arr[4].trim();
                    HoraGps = arr[5].trim();
                    break;
                }
            }
        } catch (Exception e) {
            Log.e("ERROR", "[BuscarCuentasGps()] Error: " + e.getMessage());
            utils.Log(logfile, "[BuscarCuentasGps()] Error: " + e.getMessage());
        }
    }

    public void capturaImagenFotografica() {
        // esto si vamos a registrar si la foto se tomo o no se tomo
        Log.e("INFO","[MenuDeLiquidacion](capturaImagenFotografica)cod_cuentaUlt_foto: " + infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim());
        // Desde el menú siempre se permite nueva foto, incluso si ya tomó OCR
        // Desde flujo interno (fotoOcrObligatoria) NO se resetea para no crear bucle
        if (!fotoOcrObligatoria) {
            yaTomoFotoOcr = false;
            Log.e("INFO","1 - SETEA EL VALOR DE yaTomoFotoOcr: " + yaTomoFotoOcr);
        }
        ejecutarProcesoDeFoto(cod_cuentaUlt_foto.trim() + "_" + mesUlt_foto.trim(), 1, tipoFotoDigital, 0, "", 1);
    }

    public void capturaImagenFotograficaII() {
        ejecutarProcesoDeFoto(cod_cuentaUlt_foto.trim() + "_" + mesUlt_foto.trim(), 1, tipoFotoDigital, 0, "", 1);
    }

    private void visualizarPredioLeido() {
        if (variables.ultimoregistro < 1) {
            mensajeT("No existe un ultimo predio leido", msgMedio);
            return;
        }

        abrirArchivosDeFacturacion();

        alterno = VariablesGlobales.registroactual;
        VariablesGlobales.registroactual = variables.ultimoregistro;
        leerInformacionUsuario(1);
        marcarLlegada(SecuenciaCampo.LLEGADA_ULTIMO_LEIDO);
        visualizarInformacionCliente(0);

        androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(this);
        builder.setTitle("Reprocesar el cliente");
        builder.setView(cuerpoDialogoCliente(null, "¿Reprocesa el último cliente leído?"));

        builder.setPositiveButton("Reprocesar", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                cerrarArchivosFacturacion();
            }
        });

        builder.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                VariablesGlobales.registroactual = alterno;
                leerInformacionUsuario(1);
                visualizarInformacionCliente(0);
                cerrarArchivosFacturacion();
            }
        });
        builder.show();
    }

    /** Mensaje del plano de la ruta rechazado por formato (null = todos bien). Lo deja abrirArchivosDeFacturacion. */
    private volatile String errorFormatoRuta = null;
    private boolean avisoFormatoMostrado = false;
    /** Ultima cuenta a la que se aviso que los planos no coinciden (un aviso por cuenta). */
    private String cuentaAvisadaDesalineada = "";

    /**
     * Abre los planos de la liquidacion. false si alguno no abrio; si fue por formato (registro de otra
     * longitud, ver UtilPlanos.errorFormato) ese plano queda cerrado (no se lee ni se escribe), se avisa una
     * vez con un dialogo que no se puede cerrar sin salir de la liquidacion y errorFormatoRuta queda con el mensaje.
     */
    private boolean abrirArchivosDeFacturacion() {
        UtilPlanos.ultimoErrorFormato = null;
        boolean ok = infoClienteEntrada.abrir_TablaEntradaClientes(infoClienteEntrada.getArchivo_TablaEntradaClientes());
        ok &= infoRegistroEntrada.abrir_TablaRegistroDeEntrada(infoRegistroEntrada.getArchivo_TablaRegistroDeEntrada());
        ok &= infoMedidorEntrada.abrir_TablaMedidorEntrada(infoMedidorEntrada.getArchivo_TablaMedidorEntrada());
        ok &= infoRegistroSalida.abrir_TablaRegistroSalida(infoRegistroSalida.getArchivo_TablaRegistroSalida());
        ok &= medidorSalida.abrir_TablaContadorSalida(medidorSalida.getArchivo_TablaContadorSalida());
        ok &= infoClienteSalida.abrir_TablaClienteSalida(infoClienteSalida.getArchivo_TablaClienteSalida());
        String formato = UtilPlanos.ultimoErrorFormato;
        if (formato == null && infoCobrosLiquidados.getArchivo_TablaCobrosRealizados() != null) {
            // CO_COBRO.SDA se abre en leerInformacionUsuario; su formato se revisa aqui para avisar igual.
            formato = UtilPlanos.errorFormato(new File(infoCobrosLiquidados.getArchivo_TablaCobrosRealizados()), TablaCobrosRealizados.LONGITUD_REGISTRO);
        }
        if (formato != null) {
            errorFormatoRuta = formato;
            avisarFormatoRuta(formato);
            return false;
        }
        return ok;
    }

    /** Aviso bloqueante (una sola vez): con un plano de otro formato no se liquida; al aceptar sale de la liquidacion. */
    private void avisarFormatoRuta(final String mensaje) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (avisoFormatoMostrado || isFinishing()) return;
                avisoFormatoMostrado = true;
                utils.Log(logfile, "[MenuDeLiquidacion][FORMATO] " + mensaje);
                androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(MenuDeLiquidacion.this);
                builder.setTitle("Archivos de la ruta");
                builder.setMessage(mensaje);
                builder.setCancelable(false);
                builder.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        cerrarArchivosFacturacion();
                        finish();
                    }
                });
                builder.show();
            }
        });
    }

    /** Aviso (una vez por cuenta) de que los planos no coinciden y las escrituras quedan bloqueadas. */
    private void avisarCuentasDesalineadas(String cuenta) {
        final String c = cuenta == null ? "" : cuenta.trim();
        if (ValidandoNoEnv != 0 || c.equals(cuentaAvisadaDesalineada)) return;
        cuentaAvisadaDesalineada = c;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (isFinishing()) return;
                androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(MenuDeLiquidacion.this);
                builder.setTitle("Cuenta " + c);
                builder.setMessage("Los archivos de la ruta no coinciden para esta cuenta; no se guardará nada. Avise al supervisor.");
                builder.setPositiveButton("Entendido", null);
                builder.show();
            }
        });
    }

    private void cerrarArchivosFacturacion() {
        infoClienteEntrada.Cerrar_TablaEntradaClientes();
        infoRegistroEntrada.Cerrar_TablaRegistroDeEntrada();
        infoMedidorEntrada.Cerrar_TablaMedidorEntrada();

        infoRegistroSalida.Cerrar_TablaRegistroSalida();
        medidorSalida.Cerrar_TablaContadorSalida();
        infoClienteSalida.Cerrar_TablaClienteSalida();
    }

    private void abrirArchivosPrincipales() {
        String mensaje = "";

        //Ax: cargar rutas de archivos y salir si falta uno solo!
        infoRegistroEntrada.setArchivo_TablaRegistroDeEntrada(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/REGISTRO.TXT");
        anomaliaDeLectura.setArchivo_AnomaliaDeNoLectura(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/CAUSA_NL.TXT");
        tablaTarifa.setArchivo_TablaTarifas(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/TARIFAS.TXT");
        tablaConvenio.setArchivo_TablaConvenios(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/CONVENIO.TXT");
        descripcionConcepto.setArchivo_TablaDescripcionConceptos(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/DES_CONC.TXT");
        infoMedidorEntrada.setArchivo_TablaMedidorEntrada(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/MEDIDOR.TXT");
        infoClienteEntrada.setArchivo_TablaEntradaClientes(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/CLIENTE.TXT");
        infoRegistroSalida.setArchivo_TablaRegistroSalida(VariablesGlobales.directorioactual + "/DATOSDESALIDA/REGISTRO.SDA");
        medidorSalida.setArchivo_TablaContadorSalida(VariablesGlobales.directorioactual + "/DATOSDESALIDA/MEDIDOR.SDA");
        infoClienteSalida.setArchivo_TablaClienteSalida(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CLIENTE.SDA");
        infoCobrosLiquidados.setArchivo_TablaCobrosRealizados(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CO_COBRO.SDA");
        misRangos.setArchivo_TablaRangos(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/RANGOS.TXT");

        int faltanarchivos = 0;
        File file = new File(infoRegistroEntrada.getArchivo_TablaRegistroDeEntrada());

        if (file.exists()) {
            file = new File(infoRegistroSalida.getArchivo_TablaRegistroSalida());
            if (file.exists()) {
                file = new File(infoClienteEntrada.getArchivo_TablaEntradaClientes());
                if (file.exists()) {
                    file = new File(infoClienteSalida.getArchivo_TablaClienteSalida());
                    if (file.exists()) {
                        file = new File(medidorSalida.getArchivo_TablaContadorSalida());
                        if (file.exists()) {
                            file = new File(infoMedidorEntrada.getArchivo_TablaMedidorEntrada());
                            if (file.exists()) {
                                file = new File(infoCobrosLiquidados.getArchivo_TablaCobrosRealizados());
                                if (file.exists()) {
                                    file = new File(anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura());
                                    if (file.exists()) {
                                        file = new File(tablaTarifa.getArchivo_TablaTarifas());
                                        if (file.exists()) {
                                            file = new File(descripcionConcepto.getArchivo_TablaDescripcionConceptos());
                                            if (file.exists()) {
                                                file = new File(tablaConvenio.getArchivo_TablaConvenios());
                                                if (file.exists()) {
                                                    if (leerArchivosSecundarios() == 1) {
                                                        if (!abrirArchivosDeFacturacion() && errorFormatoRuta != null) {
                                                            cerrarArchivosFacturacion();
                                                            return; // plano con otro formato: ya se aviso, no se liquida
                                                        }
                                                        inicializarVariablesSistema();

                                                        seleccionMesFacturacion();

                                                        ejecutarResumen(3);

                                                        variables.numdigitos = 0;
                                                        visualizarInformacionCliente(0);//
                                                        variables.direcciondelectura = variables.haciaadelante;
                                                        faltanarchivos = 1;
                                                        cerrarArchivosFacturacion(); //Ax* preguntar victor por los TODO
                                                    } else {
                                                        mensaje = "Faltan Archivos de \nTrabajo Verificar";
                                                        try {
                                                            // if
                                                            // (serialPort1.IsOpen)
                                                        } catch (Exception e) {
                                                            mensajeT("No disponibilidad de puerto", msgMedio);
                                                        }
                                                        cerrarProcesoFacturacion();
                                                    }
                                                } else
                                                    mensaje = "No existe:\n" + tablaConvenio.getArchivo_TablaConvenios();
                                            } else
                                                mensaje = "No existe:\n" + descripcionConcepto.getArchivo_TablaDescripcionConceptos();
                                        } else
                                            mensaje = "No existe:\n" + tablaTarifa.getArchivo_TablaTarifas();
                                    } else
                                        mensaje = "No existe:\n" + anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura();
                                } else
                                    mensaje = "No existe:\n" + infoCobrosLiquidados.getArchivo_TablaCobrosRealizados();
                            } else
                                mensaje = "No existe:\n" + infoMedidorEntrada.getArchivo_TablaMedidorEntrada();
                        } else
                            mensaje = "No existe:\n" + medidorSalida.getArchivo_TablaContadorSalida();
                    } else
                        mensaje = "No existe:\n" + infoClienteSalida.getArchivo_TablaClienteSalida();
                } else
                    mensaje = "No existe:\n" + infoClienteEntrada.getArchivo_TablaEntradaClientes();
            } else
                mensaje = "No existe:\n" + infoRegistroSalida.getArchivo_TablaRegistroSalida();
        } else
            mensaje = "No existe:" + infoRegistroEntrada.getArchivo_TablaRegistroDeEntrada();

        if (faltanarchivos == 0) {
            mensajeT(mensaje + " \n Debe Cargar Archivos...", msgLargo);
            cerrarProcesoFacturacion();
        }
        return;
    }

    private void ejecutarResumen(int TipoResumen) {
        variables.clienteactual = VariablesGlobales.registroactual;

        if (VariablesGlobales.registroactual == 0) {
            variables.clienteactual = 1;
        }

        leerInformacionUsuario(3);
        visualizarInformacionCliente(3);
        apuntadortarifareactiva = 0;
        apuntadortarifaCT = 0;
    }

    private void seleccionMesFacturacion() {
        infoClienteEntrada.lectura_TablaEntradaClientes(1);
        String mesActual = variables.convertirMesLetras(infoClienteEntrada.gettablaEntradaClientes_mes());
        variables.mesactual = mesActual + " " + infoClienteEntrada.gettablaEntradaClientes_anio() + " " + mesActual + " " + infoClienteEntrada.gettablaEntradaClientes_anio();
    }

    private void inicializarVariablesSistema() {
        variables.mesenformato = "";
        variables.fechahoy = "";
        variables.terminal = "001";
        variables.impresora = "   ";
        variables.modosupervisor = 0;
        variables.tipoimpresora = 1;
        variables.ultimotiempo = 1;
        variables.barrido = 1;

        tomarFechaSistema(variables.amd, variables.hm);
        convertirFormatoDeFecha(variables.amd, variables.fechahoy, variables.mesenformato, "AMD");
        variables.diashoy = (int) variables.calcularNumerodeDias(variables.amd);
        VariablesGlobales.totalimpresiones = 0;
    }

    private int leerArchivosSecundarios() {
        tablaClaseServicio.setArchivo_TablaClaseServicio(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/CLASE_SE.TXT");// Ax: Abreviaturas
        municipio.setArchivo_TablaMunicipios(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/MUNICIP.TXT");

        File file = new File(tablaClaseServicio.getArchivo_TablaClaseServicio());

        if (file.exists()) {
            file = new File(municipio.getArchivo_TablaMunicipios());
            if (file.exists())
                return 1;
            else

                mensajeT("Archivo No existe: " + municipio.getArchivo_TablaMunicipios(), msgLargo);
        } else
            mensajeT("Archivo No existe: " + tablaClaseServicio.getArchivo_TablaClaseServicio(), msgLargo);
        return 0;
    }

    private void cerrarProcesoFacturacion() {
        try {
            cerrarArchivosFacturacion();

            utils.MensajeTime("PROCESO CERRADO...Debe enviar lo faltante", "Enviar faltantes", this, 6);

            final File g = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/Leido.txt");
            if (!g.exists()) {
                utils.EscribirLinea(g, " ");
            }

            if (procesandoenvioenHilos == 1) {
                mensajeT("El sistema esta en proceso de envio de datos al servidor no se puede salir del sistema", msgCorto);
                return;
            }

            File archivo1 = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/EnviosGPRS.SDA");

            if (archivo1.length() > 0) {
                if (comprobarconexiones(false)) {
                    envioFacturacionHilos();
                }
            } else {
                archivo1.delete();
            }

            // EBSA no usa novedades ni aforos (la captura de novedades esta comentada): no se arman ni se envian.
            envioHilos_CertPostal_Censo_Aforos_Novedades(false, false, true, true, true); //Se hace envio de "censo" "certificado",
        } catch (Exception e) {
            mensajeT("Problema cerrando Formulario de Lecturas", msgMedio);
            e.printStackTrace();
        }
    }

    /**
     * Retorna la fecha actual en formato dd/MM/yyyy
     */
    private String getPhoneDate() {
        Calendar cal = new GregorianCalendar();
        Date date = cal.getTime();
        SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy"); //Ax. mes aparentemente ok
        String formatteDate = df.format(date);

        return formatteDate;
    }

    private void limpiarMedidores() {
        nroContador1 = "";
        TipoEnergia1 = "";
        idContador1 = "";
        lecturaTomada1 = "";
        causadenolectura1 = "";
        intentos1 = "";
        lecturaModificada11 = "";
        lecturaModificada21 = "";
        digitos1 = "";
        criticaPDA1 = "";
        lecturaAnterior1 = "";

        TipoMedida1 = "";
        TipoMedida2 = "";
        TipoMedida3 = "";
        TipoMedida4 = "";
        TipoMedida5 = "";

        nroContador2 = "";
        idContador2 = "";
        lecturaTomada2 = "";
        causadenolectura2 = "";
        intentos2 = "";
        lecturaModificada12 = "";
        lecturaModificada22 = "";
        digitos2 = "";
        criticaPDA2 = "";
        lecturaAnterior2 = "";

        nroContador3 = "";
        idContador3 = "";
        lecturaTomada3 = "";
        causadenolectura3 = "";
        intentos3 = "";
        lecturaModificada13 = "";
        lecturaModificada23 = "";
        digitos3 = "";
        criticaPDA3 = "";
        lecturaAnterior3 = "";

        nroContador4 = "";
        idContador4 = "";
        lecturaTomada4 = "";
        causadenolectura4 = "";
        intentos4 = "";
        lecturaModificada14 = "";
        lecturaModificada24 = "";
        digitos4 = "";
        criticaPDA4 = "";
        lecturaAnterior4 = "";

        nroContador5 = "";
        idContador5 = "";
        lecturaTomada5 = "";
        causadenolectura5 = "";
        intentos5 = "";
        lecturaModificada15 = "";
        lecturaModificada25 = "";
        digitos5 = "";
        criticaPDA5 = "";
        lecturaAnterior5 = "";
    }

    private void capturarAnomaliaTerreno() {
        if (!entornoPermiteLiquidar()) {
            return;
        }
        AnomaliaDeNoLectura anomaliaDeNoLectura = new AnomaliaDeNoLectura();
        anomaliaDeNoLectura.setArchivo_AnomaliaDeNoLectura(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/CAUSA_NL.TXT");

        try {
            abrirArchivosDeFacturacion();

            //if (Variables.EvaluarConServicio(InfoMedidorEntrada.ECONTADTIPOMEDIDOR.Trim()) == 0
            //        || EvaluarCargaInstalada(Variables.Consumoactual) > 0
            //        || InfoMedidorEntrada.ECONTADIDCORTADO.Trim().PadLeft(1, '0') == "1"
            //        || InfoRegistroEntrada.EREGISTCRITICA1.Trim() == "99" || InfoRegistroEntrada.EREGISTCRITICA1.Trim() == "97")//nuevo con critica
            //
            //if (validarEstadoRegistro(VariablesGlobales.registroactual, "L") == 0
            //        || infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("")
            //        || infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().equals("L")) {
            if (evaluarCargaInstalada(0) > 0 ||
                    infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("Z") ||
                    infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim().equals("X") ||
                    !infoRegistroSalida.gettablaRegistroSalida_LEIDO().trim().equals("") ||
                    infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")
                    ) {
                if (!infoRegistroSalida.gettablaRegistroSalida_LEIDO().trim().equals(""))
                    mensajeT("Cuenta ya esta Leida y Facturada \n" + "Prohibido\n" + "Modificar Factura\n", msgLargo);
                else
                    mensajeT("A las cuentas Directas o Contratadas no se le incluye novedad en Lecturas solo indique continuar", msgMedio);

                cerrarArchivosFacturacion();
                return;
            }

            VariablesGlobales.datodebusqueda = "";

            try {
                // Dialogo sobre la misma pantalla (antes: Activity ModuloDeAnomalias + onActivityResult 6676).
                DialogoCausas.mostrar(this, VariablesGlobales.directorioactual + "/DATOSDEENTRADA/CAUSA_NL.TXT",
                        new DialogoCausas.Callback() {
                            @Override
                            public void alElegir(String snumero) {
                                aplicarCausaElegida(snumero);
                            }

                            @Override
                            public void alCancelar() {
                                medidorCero = false; // igual que al volver de ModuloDeAnomalias sin elegir
                            }
                        });
            } catch (Exception e) {
                mensajeT("Error al abrir las causas de no lectura " + e.getMessage(), msgLargo);
            }

            cerrarArchivosFacturacion();
        } catch (Exception e) {
            mensajeT("Error con el controlador en causa de no lectura", msgLargo);
            e.printStackTrace();
        }
    }

    private void procesarAnomaliaSeleccionada(String anomalia) {
        causal = "";
        VariablesGlobales.datodebusqueda = anomalia.substring(0, 3).trim();

        if (VariablesGlobales.datodebusqueda.trim().length() > 0) {
            String codigo = VariablesGlobales.datodebusqueda.trim();
            cerrarRegistrosDeCuentaDirecta(codigo); // cuenta directa: la misma causal en la reactiva
            VariablesGlobales.datodebusqueda = codigo;
            if (ingresarAnomaliaNoLectura(0, VariablesGlobales.datodebusqueda.trim()) == 1) {
                yaTomoFotoOcr = false;
                procesarLectura(0, 0, "", VariablesGlobales.datodebusqueda.trim());
            } else {
                mensajeT("Anomalia de \n" + "Lectura no existe en la tabla\n", msgLargo);
            }
        }
    }

    //Ax...
    /**
     * Mismo tratamiento que tenia el retorno de ModuloDeAnomalias (onActivityResult 6676): valida el codigo
     * contra CAUSA_NL.TXT dejando cargado anomaliaDeLectura (ingresarAnomaliaNoLectura lo usa sin volver a
     * buscar) y procesa. La confirmacion "Acepta Anomalia seleccionada?" ya la hizo el dialogo con
     * Aceptar / segundo toque, por eso no se pregunta otra vez.
     */
    private void aplicarCausaElegida(String snumero) {
        medidorCero = false;
        causal = snumero == null ? "" : snumero;
        // La causa 0 es "sin causa": no se acepta aunque se digite (DialogoCausas tampoco la lista).
        if (AnomaliaDeNoLectura.normalizarCodigo(causal).equals("0")) {
            mensajeT("La causa 0 no es una anomalia de no lectura", msgCorto);
            causal = "";
            return;
        }
        if (anomaliaDeLectura.abrir_AnomaliaDeNoLectura(anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura())) {
            anomaliaDeLectura.buscarbinario_AnomaliaDeNoLectura(causal);
            anomaliaDeLectura.Cerrar_AnomaliaDeNoLectura();
        }
        if (anomaliaDeLectura.getEncontro_AnomaliaDeNoLectura() == 0) {
            mensajeT("Anomalia no existe en la Tabla\n" + causal.trim(), msgCorto);
            causal = "";
            return;
        }
        // Se usa el codigo tal como esta en CAUSA_NL.TXT (3 posiciones, relleno con espacios): es el mismo
        // valor que devolvia la lista de ModuloDeAnomalias y el que procesarAnomaliaSeleccionada recorta.
        causal = String.format("%-3s", anomaliaDeLectura.getanomaliaDeNoLectura_CODIGO());
        escribeResumenTiempo("Causa " + causal.trim() + " " + anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION().trim()
                + "|" + VariablesGlobales.registroactual);
        // Las causas 9 y 15 conservan la confirmacion explicita que pedia ModuloDeAnomalias.
        String codigo = AnomaliaDeNoLectura.normalizarCodigo(causal);
        if (codigo.equals("9") || codigo.equals("15")) {
            MostrarAlertDialog("Causal de no lectura", "¿Acepta la anomalía seleccionada?\n" + causal.trim() + " · "
                    + DialogosLectura.oracion(anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION()), "ProcesarAnomalias");
            return;
        }
        pedirInformeYProcesar();
    }

    /** Informe escrito de la causal (EBSA): lo pone ingresarAnomaliaNoLectura en REGISTRO.SDA. Solo modo manual. */
    private String informeCausalPendiente = null;

    /**
     * EBSA: toda causal lleva informe escrito, obligatorio y antes de la foto. Se pide aqui, despues de elegir
     * (y confirmar, en las causas 9 y 15) y antes de procesar, porque la foto la dispara procesarLectura.
     * Cancelar el informe cancela la causal.
     */
    private void pedirInformeYProcesar() {
        final String causaElegida = causal;
        String titulo = causaElegida.trim() + " - " + anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION().trim();

        // Subcausales: si la causal las tiene, el tecnico escoge una y su descripcion es el informe.
        java.util.List<String> subcausales = com.gselectroCaqueta.moduloanomalias.DialogoSubcausales.de(dirEntrada(), causaElegida);
        if (!subcausales.isEmpty()) {
            com.gselectroCaqueta.moduloanomalias.DialogoSubcausales.mostrar(this, "Subcausal: " + titulo, subcausales,
                    new com.gselectroCaqueta.moduloanomalias.DialogoSubcausales.Callback() {
                        @Override
                        public void alElegir(String descripcion) {
                            procesarConInforme(causaElegida, descripcion, "Subcausal");
                        }

                        @Override
                        public void alCancelar() {
                            causal = "";
                            informeCausalPendiente = null;
                            mensajeT("Causal cancelada: escoja la subcausal", msgMedio);
                        }
                    });
            return;
        }

        DialogoInforme.mostrar(this, titulo, new DialogoInforme.Callback() {
            @Override
            public void alAceptar(String informe) {
                procesarConInforme(causaElegida, informe, "Informe causal");
            }

            @Override
            public void alCancelar() {
                causal = "";
                informeCausalPendiente = null;
                mensajeT("Causal cancelada: el informe es obligatorio", msgMedio);
            }
        });
    }

    /** La causal con su informe (escrito o el de la subcausal): ingresarAnomaliaNoLectura lo pone en REGISTRO.SDA. */
    private void procesarConInforme(String causaElegida, String informe, String origen) {
        causal = causaElegida;
        informeCausalPendiente = informe;
        escribeResumenTiempo(origen + " " + causaElegida.trim() + ": " + informe + "|" + VariablesGlobales.registroactual);
        try {
            ProcesarAnomalias();
        } finally {
            informeCausalPendiente = null;
        }
    }

    public void ProcesarAnomalias() {
        abrirArchivosDeFacturacion();
        procesarAnomaliaSeleccionada(causal);
        causal = "";
        cerrarArchivosFacturacion();
    }

    /**
     * Cuerpo de un dialogo de la lectura: aviso ambar opcional, la pregunta y la caja con la cuenta, el medidor y la
     * direccion del cliente cargado (el que se va a imprimir, reprocesar o liquidar).
     */
    private View cuerpoDialogoCliente(String aviso, String mensaje) {
        LinearLayout c = DialogosLectura.cuerpo(this);
        if (aviso != null && !aviso.trim().isEmpty()) DialogosLectura.aviso(c, aviso);
        if (mensaje != null && !mensaje.trim().isEmpty()) DialogosLectura.texto(c, mensaje);
        String cuenta = "", medidor = "", direccion = "";
        try {
            cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
            medidor = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim();
            direccion = infoClienteEntrada.gettablaEntradaClientes_Direccion().trim();
        } catch (Exception ignored) {
        }
        DialogosLectura.contexto(c, DialogosLectura.lineaCliente(cuenta, medidor), direccion);
        return DialogosLectura.desplazable(c);
    }

    /** Primera linea de MensajeAlerta (el motivo, sin lecturas ni consumos) en tipo oracion; null si no hay. */
    private static String motivoAlerta(String mensajeAlerta) {
        if (mensajeAlerta == null || mensajeAlerta.trim().isEmpty()) return null;
        String motivo = DialogosLectura.oracion(mensajeAlerta.trim().split("\n")[0]);
        return motivo.isEmpty() ? null : motivo + ".";
    }

    //Ax: metodo para lanzar AlertDialog (que es asincrono) y post-ejecutar algun otro metodo con el parametro 'metodo'
    public void MostrarAlertDialog(String titulo, String mensaje, final String NombreMetodo) { //Crea un alertDialog con si-no y espera hasta un clic SI o No
        String[] verbos = verbosAlertDialog(NombreMetodo);
        MostrarAlertDialog(titulo, mensaje, NombreMetodo, verbos[0], verbos[1], null);
    }

    /** Verbos de los botones de MostrarAlertDialog por 'NombreMetodo': {boton No (negativo), boton Si (positivo)}. */
    private static String[] verbosAlertDialog(String NombreMetodo) {
        switch (NombreMetodo) {
            case "ProcesarAnomalias":
                return new String[]{"Cambiar", "Aceptar anomalía"};
            case "ProcesarCuentaDirecta":
            case "ProcesarLectura":
            case "procesarLectura2":
                return new String[]{"Procesar novedad", "Liquidar medida"};
            case "validarconexion":
                return new String[]{"Desactivar envío", "Activar envío"};
            case "ImpresionLote":
                return new String[]{"Cancelar", "Imprimir resumen"};
            case "procesoDeLiquidacionEImpresion20":
                return new String[]{"No imprimir", "Imprimir factura"};
            case "liquidacionautomatica":
            case "liquidacionautomatica_2":
                return new String[]{"Manual", "Automática"};
            case "reimpresiondefactura":
                return new String[]{"Cancelar", "Reimprimir factura"};
            default:
                return new String[]{"No", "Sí"};
        }
    }

    /**
     * Igual que MostrarAlertDialog(titulo, mensaje, NombreMetodo) con los verbos de los botones dados.
     *
     * @param textoNo   boton negativo (la rama "No" de NombreMetodo).
     * @param textoSi   boton positivo (la rama "Si" de NombreMetodo).
     * @param contenido cuerpo completo del dialogo (ya trae el mensaje); null = solo el mensaje.
     */
    public void MostrarAlertDialog(String titulo, String mensaje, final String NombreMetodo, String textoNo, String textoSi, View contenido) {
        final androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(MenuDeLiquidacion.this);

        builder.setTitle(titulo);
        if (contenido != null) {
            builder.setView(contenido);
        } else {
            builder.setMessage(mensaje);
        }

        builder.setPositiveButton(textoSi, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();

                switch (NombreMetodo) { //Esto es para reusar este metodo 'MostrarAlertDialog' con mas llamados en 'NombreMetodo'
                    case "ProcesarAnomalias":
                        pedirInformeYProcesar(); // EBSA: informe obligatorio antes de procesar la causal
                        break;

                    case "ProcesarCuentaDirecta": // [SI] liquidar medida: lo mismo que hacia el retorno de AlertaCuentaD
                        abrirArchivosDeFacturacion();
                        cerrarRegistrosDeCuentaDirecta(""); // la reactiva de la directa se cierra con consumo 0
                        banderaCuentaContratada = 1;
                        procesarLectura(1, 0, lecturaT, "XY");
                        banderaCuentaContratada = 0;
                        break;

                    case "ProcesarLectura": {
                        String lecturaDigitada = txtElectura.getText().toString().trim();
                        cerrarRegistrosDeCuentaDirecta(""); // la reactiva de la directa se cierra con consumo 0
                        procesarLectura(1, 0, lecturaDigitada, "XY");
                        activaLectorBarras = true;
                        cerrarArchivosFacturacion();
                        break;
                    }

                    case "procesarLectura2": //Para Cuenta Contratada
                        banderaCuentaContratada = 1;
                        procesarLectura(cc_indlectura, cc_primero, cc_lecturaact, cc_causaact);
                        banderaCuentaContratada = 0;
                        break;

                    case "adicionarNovedad":
                        banderaadicionarNovedad = 1;
                        adicionarNovedad(2, 0);
                        banderaadicionarNovedad = 0;
                        break;

                    case "validarconexion":
                        conexionGPRSActiva = 1;
                        envioFacturacionHilos();
                        break;

                    case "ImpresionLote":
                        GeneracionImpresionEnLote(VariablesGlobales.rangoinicialimpresion, VariablesGlobales.rangofinalimpresion);
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        visualizarInformacionCliente(0);
                        cerrarArchivosFacturacion();
                        break;

                    case "procesoDeLiquidacionEImpresion20":
                        ventanaConsumo = false;
                        if (reimpresion_factura) {//indica que este llamado se realizo desde menu 'reimprimir factura' y no desde 'procesarLectura'
                            procesoDeLiquidacionEImpresion3();
                        } else {
                            procesoDeLiquidacionEImpresion2();
                        }

                        break;

                    case "liquidacionautomatica":
                        MODO = "AUTO";
                        myThread.interrupt();
                        ColaImpresion.esperarVacia(3000); // no cortar una factura en curso (< 5 s de ANR)
                        VariablesGlobales.btPrintService.stop();
                        msgAdmon = "Liquidación automática";
                        mensajeAdm(MenuDeLiquidacion.this);
                       // 1. RESUMEN_ENVIOSGPRS.TXT
                       // 2. RESUMEN_REGISTRO.TXT
                       // 3. RESUMEN_TABLADB.TXT

                        File ArchivoResumen = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/RESUMEN_ENVIOSGPRS.TXT");
                        if (ArchivoResumen.exists()) {
                            metodo = "liquidacionautomatica2";// del menu
                        } else {
                            ArchivoResumen = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/RESUMEN_REGISTRO.TXT");
                            if (ArchivoResumen.exists()) {
                                metodo = "liquidacionautomatica1";// del men
                            }   else {
                                metodo = "liquidacionautomatica3";// del men
                            }
                        }
                        TaskHelper.execute(new AsyncCallWS(), metodo);
                        break;

                    case "liquidacionautomatica_2":
                        modoRetorna = true;
                        IncluirDatosEnModoAutomatico();
                        break;

                    case "reimpresiondefactura":

                        if (!infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("L")
                                && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("N")
                                && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E")) {
                            limpiarMedidores();
                            tiempoInactivolaImpresora = 0;
                            reimpresion_factura = true;
                            procesoDeLiquidacionEImpresion(3);
                        } else
                            mensajeT("Predio NO se Imprime validar con el supervisor", msgLargo);

//                        // fin del proceso de reimpresion
                        break;
                }
            }
        });

        builder.setNegativeButton(textoNo, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();

                switch (NombreMetodo) {
                    case "ProcesarAnomalias":
                        causal = "";
                        break;
                    case "ProcesarCuentaDirecta": // [NO]: no liquida; la novedad se registra desde el menu
                        activaLectorBarras = true;
                        cerrarArchivosFacturacion();
                        break;
                    case "ProcesarLectura":
                        activaLectorBarras = true;
                        cerrarArchivosFacturacion();
                        break;
                    case "procesarLectura2": //Para Cuenta Contratada
                        banderaCuentaContratada = -1;
                        procesarLectura(cc_indlectura, cc_primero, cc_lecturaact, cc_causaact);
                        banderaCuentaContratada = 0;
                        break;
                    case "adicionarNovedad":
                        banderaadicionarNovedad = -1;
                        adicionarNovedad(1, 0);
                        banderaadicionarNovedad = 0;
                        break;
                    case "validarconexion":
                        conexionGPRSActiva = 0;
                        break;
                    case "ImpresionLote":
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        visualizarInformacionCliente(0);
                        cerrarArchivosFacturacion();
                        break;
                    case "procesoDeLiquidacionEImpresion20":
                        ventanaConsumo = false;
                        facturaNoImpresaPorTecnico = true; // sin factura no sale la carta

                        if (reimpresion_factura) {
                            reimpresion_factura = false;
                            VariablesGlobales.registroactual = alterno; // Ojo aqui podria pasar algo raro
                            leerInformacionUsuario(1);
                            visualizarInformacionCliente(0);
                            cerrarArchivosFacturacion();
                            limpiarMedidores();
                        }

                        procesarLectura3();
                        break;
                    case "liquidacionautomatica":
                        MODO = "MANU";
                        File ArchivoResumen = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/RESUMENLECTURAS2.TXT");
                        if (ArchivoResumen.exists()) {
                            IncluirDatosEnModoAutomatico2();
                        } else {
                            IncluirDatosEnModoAutomatico();
                        }
                        break;

                    case "liquidacionautomatica_2":
                        modoRetorna = false;
                        break;

                    case "reimpresiondefactura":
                        reimpresion_factura = false;
                        VariablesGlobales.registroactual = alterno;
                        leerInformacionUsuario(1);
                        visualizarInformacionCliente(0);
                        cerrarArchivosFacturacion();
                        limpiarMedidores();
                        break;
                }
            }
        });

        builder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialogInterface) {
                dialogInterface.dismiss();
                switch (NombreMetodo) {
                    case "ProcesarAnomalias":
                        causal = "";
                        break;
                    case "ProcesarCuentaDirecta": // [NO]: no liquida; la novedad se registra desde el menu
                        activaLectorBarras = true;
                        cerrarArchivosFacturacion();
                        break;
                    case "ProcesarLectura":
                        activaLectorBarras = true;
                        cerrarArchivosFacturacion();
                        break;
                    case "procesarLectura2": //Para Cuenta Contratada
                        banderaCuentaContratada = -1;
                        procesarLectura(cc_indlectura, cc_primero, cc_lecturaact, cc_causaact);
                        banderaCuentaContratada = 0;
                        break;
                    case "adicionarNovedad":
                        banderaadicionarNovedad = -1;
                        adicionarNovedad(1, 0);
                        banderaadicionarNovedad = 0;
                        break;
                    case "validarconexion":
                        conexionGPRSActiva = 0;
                        break;
                    case "ImpresionLote":
                        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                        visualizarInformacionCliente(0);
                        cerrarArchivosFacturacion();
                        break;
                    case "procesoDeLiquidacionEImpresion20":
                        ventanaConsumo = false;
                        facturaNoImpresaPorTecnico = true; // sin factura no sale la carta

                        if (reimpresion_factura) {
                            reimpresion_factura = false;
                            VariablesGlobales.registroactual = alterno;// Ojo aqui podria hacer algo raro
                            leerInformacionUsuario(1);
                            visualizarInformacionCliente(0);
                            cerrarArchivosFacturacion();
                            limpiarMedidores();
                        }

                        procesarLectura3();
                        break;
                    case "liquidacionautomatica":
                        MODO = "MANU";
                        File ArchivoResumen = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/RESUMENLECTURAS2.TXT");
                        if (ArchivoResumen.exists()) {
                            IncluirDatosEnModoAutomatico2();
                        } else {
                            IncluirDatosEnModoAutomatico();
                        }
                        break;

                    case "liquidacionautomatica_2":
                        modoRetorna = false;
                        break;

                    case "reimpresiondefactura":
                        reimpresion_factura = false;
                        VariablesGlobales.registroactual = alterno;
                        leerInformacionUsuario(1);
                        visualizarInformacionCliente(0);
                        cerrarArchivosFacturacion();
                        limpiarMedidores();
                        break;
                }
            }
        });
//        builder.setOnDismissListener(new DialogInterface.OnDismissListener() {
//            @Override
//                    case "procesoDeLiquidacionEImpresion20":
//
//

        builder.create().show();
    }

    private int ingresarAnomaliaNoLectura(int consumoafacturar, String causaact) {
        int registros;
        int regactual;
        String causa2 = "";
        double totalconsumo;
        double promreal;
        variables.consumoactual = 0;
        if (infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim().equals(""))
            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("0");

        totalconsumo = Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1().trim())
                + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2().trim())
                + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3().trim())
                + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4().trim())
                + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5().trim())
                + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo6().trim());

        promreal = (double) ((int) (totalconsumo / (double) 6));

        if ((totalconsumo - (promreal * (double) 6)) > 0)
            ++promreal;

        if (parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_INTENTOS()) > 5) {
            if (indicadorManual == 0) {
                mensajeT("Numero de Intentos\n ya fueron ejecutadas\nAcceso no permitido", msgMedio);
            }
            return (0);
        }

        if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().length() > 0) {
            if (indicadorManual == 0) {
                mensajeT("El cliente fue liquidado por\nAnomalia de No Lectura", msgLargo);
            }
            return (0);
        }

        if (indicadorManual == 1) {
            String causa = "";

            if (parseStringToInteger(causaact) > 0) {
                causa = causaact;
            }

            if (anomaliaDeLectura.abrir_AnomaliaDeNoLectura(anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura())) {
                {
                    anomaliaDeLectura.buscarbinario_AnomaliaDeNoLectura(causa);
                }

                if (anomaliaDeLectura.getEncontro_AnomaliaDeNoLectura() == 0) {
                    if (indicadorManual == 0) {
                        mensajeT("Anomalia no existe en la Tabla\n" + causa, msgLargo);
                    }
                    return (0);
                }
            }
        }

        tomarFechaSistema(medidorSalida.gettablaContadorSalida_FECHALECTURA(), medidorSalida.gettablaContadorSalida_HORALECTURA());
        medidorSalida.settablaContadorSalida_Fechalectura(variables.amd);
        medidorSalida.settablaContadorSalida_HORALECTURA(variables.hm);

        infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
        infoRegistroSalida.settablaRegistroSalida_causadenolectura(anomaliaDeLectura.getanomaliaDeNoLectura_CODIGO());
        infoRegistroSalida.settablaRegistroSalida_lecturatomada("0000000000");
        if (indicadorManual == 0 && informeCausalPendiente != null) {
            // Informe de la causal (DialogoInforme ya lo dejo en 30 caracteres como maximo).
            infoRegistroSalida.settablaRegistroSalida_informe(informeCausalPendiente);
        }
        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ingresarAnomaliaNoLectura;" + getPhoneDate() + "-" + getPhoneHour();
        escribeResumenTiempo(variableResumenLiquidacion + " " + "ingresarAnomaliaNoLectura: Posicion Actual|" + VariablesGlobales.registroactual);
        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
        tomarFechaSistema(medidorSalida.gettablaContadorSalida_FECHALECTURA(), medidorSalida.gettablaContadorSalida_HORALECTURA());
        infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + ((parseStringToInteger(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO()) + 0)));
        infoClienteSalida.settablaClienteSalida_INDFACTURACION("L");
        variables.estado = "5";

        if (infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim().equals(""))
            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("0");

        switch (anomaliaDeLectura.getanomaliaDeNoLectura_FACTURAPROMEDIO().charAt(0)) {  //enerca no usa CT
            case 'L':

                infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("0");
                if (!infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R"))
                    infoClienteSalida.settablaClienteSalida_consumo2("0");
                else
                    infoClienteSalida.settablaClienteSalida_consumo1("0");

                break;
            case 'C':

                if (infoClienteEntrada.gettablaEntradaClientes_cargainstalada().trim().length() == 0)
                    infoClienteEntrada.settablaEntradaClientes_cargainstalada("0");
                if (infoClienteEntrada.gettablaEntradaClientes_dato().trim().length() == 0)
                    infoClienteEntrada.settablaEntradaClientes_dato("0");

                double carga = variables.ejecutarAjusteUnidades(Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_cargainstalada().trim()));
                infoClienteEntrada.settablaEntradaClientes_cargainstalada("" + (int) carga);

                if (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()) == 1) {
                    if (String.format("%1$1s", infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()).equals("1")) {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT")) {
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + variables.ejecutarAjusteUnidades(Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())))));
                        }

                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades((Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())))));
                    } else {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().replace(",", ".").trim()) + variables.ejecutarAjusteUnidades(Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_cargainstalada().replace(",", ".").trim()) * Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_dato().replace(",", ".").trim()) / 100))));

                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades((Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_cargainstalada().replace(",", ".").trim()) * Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_dato().replace(",", "").trim()) / 100))));
                    }

                    //  if (infoRegistroEntrada...gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                    //  else
                    if (!infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R"))
                        infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));
                    else
                        infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));
                } else {
                    if (infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")) {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + variables.ejecutarAjusteUnidades(Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim()))) + ""));
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(
                                (Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())))));
                    } else {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + variables.ejecutarAjusteUnidades((Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_cargainstalada().trim()) * Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_dato().trim()) / 100))) + ""));//se retira * parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral())
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(((Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_cargainstalada().trim()) * Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_dato().trim()) / 100)))));//se retira * parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral())
                    }

                    if (!infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R"))
                        infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()) * parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()));
                    else
                        infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO())* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()));
                }
                break;
            case 'M':
                double promedio = variables.ejecutarAjusteUnidades(Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim()));
                infoRegistroEntrada.settablaRegistroDeEntrada_Consumopromediocliente("" + promedio);

                if (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()) == 1) {
                    if (infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")) {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + variables.ejecutarAjusteUnidades(Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim()))) + ""));

                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(
                                (Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())))));
                    } else {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())) + ""));
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente()));
                    }
                    //  if (infoRegistroEntrada...gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                    // else
                    if (!infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R"))
                        infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));
                    else
                        infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));
                } else {
                    if (infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")) {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + variables.ejecutarAjusteUnidades(Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim()))) + ""));
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(
                                (Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())))));
                    } else {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())) + ""));//* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral())
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + (Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()))));// * * parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral())
                    }
                    String datover=  infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()+"-- "+infoClienteEntrada.gettablaEntradaClientes_Bimestral();
                    if (!infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R"))
                        infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));//* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim())
                    else
                        infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));//* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim())
                }
                break;
            case 'P':
                double promediosector = variables.ejecutarAjusteUnidades(
                        Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediosector().trim()));
                infoRegistroEntrada.settablaRegistroDeEntrada_Consumopromediosector("" + promediosector);
                if (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()) == 1) {
                    if (infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")) {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))

                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + variables.ejecutarAjusteUnidades(Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim()))) + ""));
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(
                                (Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())))));
                    } else {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))

                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediosector().trim())) + ""));
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger(
                                infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediosector()));
                    }

                    if (!infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R"))
                        infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));
                    else
                        infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));
                } else {
                    if (infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")) {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))

                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + variables.ejecutarAjusteUnidades(Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte()))) + ""));
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(
                                (Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())))));
                    } else {
                        infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger(((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediosector().trim()))) + ""));// * * parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral())
                        infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + (Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediosector().trim())* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()))));//* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral())
                    }
                    if (!infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R"))
                        infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));//* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim())
                    else
                        infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));//* parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim())
                }

                break;
            case 'N':

                if (infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")) {
                    if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                        infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger(variables.ejecutarAjusteUnidades(Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())) + ""));
                    infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger("" + variables
                            .ejecutarAjusteUnidades((Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim())))));
                } else {
                    if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))
                        infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO()));
                }
                if (infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().equals("CT"))
                    infoClienteSalida.settablaClienteSalida_consumo3("" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()));
                else if (!infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R"))
                    infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO()));
                else
                    infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO()));

                break;
        }
        tomarFechaSistema(infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA(),
                infoRegistroSalida.gettablaRegistroSalida_HORALECTURA());
        infoRegistroSalida.settablaRegistroSalida_fechalectura(variables.amd);
        infoRegistroSalida.settablaRegistroSalida_horalectura(variables.hm);
        VariablesGlobales.totalcausasnolectura++;
        return 1;
    }

    private void ejecutarBusquedaCliente() {
        try {
            VariablesGlobales.datodebusqueda = "";
            VariablesGlobales.tipodebusqueda = 0;
            secuencia().iniciarBusqueda(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim(), variables.clienteactual,
                    System.currentTimeMillis());

            //Ax: abre intent ModuloBusquedaCuenta y cuando vuelve se identifica con el ID (BUSQUEDA_REQUEST_CODE)
            Intent intent = new Intent(MenuDeLiquidacion.this, ModuloBusquedaCuenta.class);
            startActivityForResult(intent, BUSQUEDA_REQUEST_CODE);

//            if (!VariablesGlobales.datodebusqueda.equals("")) // realizar Busqueda
        } catch (Exception e) {
            mensajeT("Problema en el modulo de busqueda", msgMedio);
            e.printStackTrace();
        }
    }

    private int buscarCuentaMedidor(String medidor, int modeloBusqueda) {
        int ultimoregistro;

        abrirArchivosDeFacturacion();

        ultimoregistro = VariablesGlobales.registroactual;

        if (VariablesGlobales.tipodebusqueda == 2) {  //Ax: se cambia esta logica ya que la clase modulo de busqueda no es igual a la original
            // incluir aqui que se encontro el registro del la cuenta
            if (!buscarApuntadorCliente(medidor)) {
                infoMedidorEntrada.setEncontro_TablaMedidorEntrada(0);//infoClienteEntrada.getTotal_TablaEntradaClientes()
            } else {
                infoMedidorEntrada.setEncontro_TablaMedidorEntrada(parseStringToInteger(miApuntador.getapuntadorCliente_APUNTADOR()));
            }
        } else {
            infoMedidorEntrada.setEncontro_TablaMedidorEntrada(Integer.parseInt(VariablesGlobales.datodebusqueda));// infoClienteEntrada.getEncontro_TablaEntradaClientes()
        }

        if (infoMedidorEntrada.getEncontro_TablaMedidorEntrada() > 0) {
            if (VariablesGlobales.tipodebusqueda == 1) {//Ax: antes VariablesGlobales.tipodebusqueda != 2.
                //[Ma] Analizar este posicionamiento
                VariablesGlobales.registroactual = infoMedidorEntrada.getEncontro_TablaMedidorEntrada();//parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_primerregistro());
                leerInformacionUsuario(1);
            } else {
                //[Ma] sera que leera otro cliente?
                variables.clienteactual = infoMedidorEntrada.getEncontro_TablaMedidorEntrada();
                leerInformacionUsuario(3);
            }

            registrarResultadoBusqueda(true, false);
            visualizarInformacionCliente(0);
            cerrarArchivosFacturacion();
            // planear toda la entrega por este lado
            if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E") && !variables.impresora.equals("LE4") && !variables.impresora.trim().equals("") && !variables.impresora.trim().equals("001")) {
                realizarEntregaPredio();
                variables.impresora = "   ";
            }
        } else {
            VariablesGlobales.registroactual = ultimoregistro; //[Ma] analizar esta posicion
            leerInformacionUsuario(1);
            variables.impresora = "   ";

            registrarResultadoBusqueda(false, false);
            mensajeT("No existe: " + medidor, msgMedio);
            cerrarArchivosFacturacion();
        }
        return (0);
    }

    private boolean buscarApuntadorCliente(String apuntador) { // buscar el codigo o apuntador por el nombre de cuenta
        if (apuntador.length() >= 9) {
            if (apuntador.length() > 9)
                apuntador = apuntador.substring(0, 9);

            miApuntador.archivo_ApuntadorCliente = VariablesGlobales.directorioactual + "/DatosDeEntrada/IDClientes.TXT";
            File file = new File(miApuntador.archivo_ApuntadorCliente);

            if (file.exists()) {
                if (miApuntador.abrir_ApuntadorCliente(miApuntador.archivo_ApuntadorCliente)) {
                    miApuntador.buscarbinario_ApuntadorCliente(apuntador);
                    if (miApuntador.encontro_ApuntadorCliente > 0) {
                        miApuntador.Cerrar_ApuntadorCliente();
                        return true;
                    }
                    miApuntador.Cerrar_ApuntadorCliente();
                }
            }
        }
        return false;
    }

    private boolean realizarEntregaPredio() { // REALIZAR ENTREGA INDEPENDIENTE

        if (!autorizacion()) {
            txtElectura.setText("");
            return false;
        }

        // /se debe de incluir aqui el proceso si es entrega
        return false;
    }

    private int irUltimoRegistro() {
        int tmpreg = VariablesGlobales.registroactual;

        VariablesGlobales.registroactual = infoRegistroEntrada.getTotal_TablaRegistroDeEntrada() + 1;

        llegadaForzada = SecuenciaCampo.LLEGADA_ULTIMO;
        int ok = retrocedeRegistro();
        llegadaForzada = null;
        if (ok == 0) {
            VariablesGlobales.registroactual = tmpreg;
            if (indicadorManual == 0) {
                txtElectura.setEnabled(true);
            }
            return 0;
        }
        if (indicadorManual == 0) {
            txtElectura.setEnabled(true);
        }
        return (1);
    }

    private int irPrimerRegistro() {
        int tmpreg = VariablesGlobales.registroactual;

        VariablesGlobales.registroactual = 0;

        llegadaForzada = SecuenciaCampo.LLEGADA_PRIMERO;
        int ok = avanzarRegistro();
        llegadaForzada = null;
        if (ok == 0) {
            VariablesGlobales.registroactual = tmpreg;
            if (indicadorManual == 0) {
                txtElectura.setEnabled(true);
            }
            return (0);
        }

        if (indicadorManual == 0) {
            txtElectura.setEnabled(true);
        }
        return (1);
    }

    @SuppressLint("NewApi")
    private void txtLecturaActualKeyPress(int actionId) {
        if (!txtElectura.getText().toString().matches("^[0-9]*$")) {
            txtElectura.setText("");
            return;
        }

        if (lblpuntero.getText().toString().trim().substring(1, 9).equals("CONCLUIDO")) {
            visualizarInformacionCliente(4);
            txtElectura.setText("");
            txtElectura.setEnabled(true);
            return;
        }
        Log.e("INFO", "fecha-proceso: " + VariablesGlobales.fechaproceso);

        if (lblpuntero.getText().toString().trim().substring(1, 9).equals("TERMINADO")) {
            visualizarInformacionCliente(3);
            txtElectura.setText("");

            final File nombreDeArchivo = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/LEIDO.TXT");

            androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(this);
            builder.setTitle("Terminar la facturación");
            builder.setMessage("Leídos: " + VariablesGlobales.totalprediosleidos + " de "
                    + infoClienteEntrada.getTotal_TablaEntradaClientes() + ". ¿Ya terminó la facturación de la ruta?");

            builder.setPositiveButton("Terminar ruta", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    try {
                        RandomAccessFile writer = new RandomAccessFile(nombreDeArchivo, "rw");
                        writer.close();

                        cerrarProcesoFacturacion();
                        return;
                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });

            builder.setNegativeButton("Seguir revisando", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                }
            });
            builder.show();
        }

        if (!autorizacion()) {
            txtElectura.setText("");
            return;
        }

        // /se debe de incluir aqui el proceso si es entrega
        if (VariablesGlobales.getTipoDeRuta().trim().equals("E")) {//infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E")

            // realizar proceso de entrega

            activaLectorBarras = false;
            abrirArchivosDeFacturacion();

            if (validarEstadoRegistro(VariablesGlobales.registroactual, "L") == 0) {
                valorLeidoFactura = "" + (Double.parseDouble(VariablesGlobales.minimovalorentrega.trim()) + 1);//
                validarEstadoCliente(variables.clienteactual, false, "E");
                if (!puedeContinuarConTomaLectura()) return;
                yaTomoFotoOcr = true;
                Log.e("INFO","2 - SETEA EL VALOR DE yaTomoFotoOcr: " + yaTomoFotoOcr);
                procesarLectura(0, 0, "", "99");
                if (ventanaConsumo) return;
            } else {
                mensajeT("Error De ENTREGA\n" + "Cliente ya ENTREGADO\n" + "PROSIGA CON LA PROXIMA CUENTA", msgMedio);
            }

            activaLectorBarras = true;
            cerrarArchivosFacturacion();
            txtElectura.setText("");
            return;
        } else {
            if (txtElectura.getText().toString().length() == 0)// || txtLecturaActual.getText().toString().length() == 1
            {
                abrirArchivosDeFacturacion();
                if ((!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals(" ")) && (!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("L")) && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().equals("L")) {
                    mensajeT("Error al Facturar\n" + "Cliente liquidado\n" + "y facturado\n" + "no se puede tomar lectura\n", msgLargo);

                    txtElectura.setText("");
                    cerrarArchivosFacturacion();
                    return;
                }
                if (variables.evaluarConServicio(infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim()) == 0 || String.format("%1$1s", infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()).equals("1")) {//|| evaluarCargaInstalada(variables.consumoactual) > 0
                    if (txtElectura.getText().equals("")) {
                        txtElectura.setText("");
                        activaLectorBarras = false;
                        String titulo = ""; //cv001
                        String mensaje = "";
                        String textoNo = "Procesar novedad"; // [NO]: no liquida (la novedad se registra desde el menu)

                        if (indicadorManual == 0) // nuevo para cuando se le da automatico si esta en 1
                        {
                            if (String.format("%1$1s", infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()).equals("1")) {
                                titulo = "Medidor retirado";
                                mensaje = "¿Cómo registra este medidor?";
                                textoNo = "Aplicar novedad";
                            } else {
                                titulo = "Carga directa";
                                mensaje = "¿Cómo registra esta cuenta?";
                            }
                        }

                        MostrarAlertDialog(titulo, mensaje, "ProcesarLectura", textoNo, "Liquidar medida", cuerpoDialogoCliente(null, mensaje));
                    }
                    return;
                }
                cerrarArchivosFacturacion();
            } else {
                if (actionId == 6 || actionId == 5) {//Axx 5  6  //Ax. antes tenia adiionado ...&& event.getKeyCode() == KeyEvent.KEYCODE_ENTER 555

                    // AQUI DEBEMOS PONER EL CONTROL DEL CODIGO DE BARRAS
                    if (VariablesGlobales.obligabarras.trim().equals("1") && !variables.impresora.substring(0, 2).equals("LE")
                            && infoRegistroSalida.gettablaRegistroSalida_COMENTARIO1().trim().equals("")) {
                        mensajeT("NO SE HA LEIDO \nEL CODIGO DE BARRAS\n" + VariablesGlobales.obligabarras, msgMedio);
                        txtElectura.setText("");
                        return;
                    }

                    activaLectorBarras = false;
                    abrirArchivosDeFacturacion();

                    if (validarEstadoRegistro(VariablesGlobales.registroactual, "L") == 0) {
                        txtElectura.setText(reemplazarDatos(txtElectura.getText().toString()));
                        //Kimberly nuevo
                        if (variables.evaluarConServicio(infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim()) == 0  || String.format("%1$1s", infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()).equals("1")
                                ) {//|| evaluarCargaInstalada(variables.consumoactual) > 0mirar para ebsa || infoRegistroEntrada.getTablaRegistroDeEntrada_critica1().trim().equals("99") || infoRegistroEntrada.getTablaRegistroDeEntrada_critica1().trim().equals("97")
                            if (indicadorManual == 0) //nuevo para cuando se le da automatico si esta en 1
                            {
                                lecturaT = "0"; //txtElectura.getText().toString().trim();
                                // Dialogo en la misma ventana (antes Activity AlertaCuentaD + onActivityResult 6685):
                                // no se sale de la liquidacion ni se pierden apuntadores.
                                    if (infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim().equals("1")) {
                                        MostrarAlertDialog("Medidor retirado", "¿Cómo registra este medidor?", "ProcesarCuentaDirecta",
                                                "Aplicar novedad", "Liquidar medida", cuerpoDialogoCliente(null, "¿Cómo registra este medidor?"));
                                    } else {
                                        MostrarAlertDialog("Carga directa", "¿Cómo registra esta cuenta?", "ProcesarCuentaDirecta",
                                                "Procesar novedad", "Liquidar medida", cuerpoDialogoCliente(null, "¿Cómo registra esta cuenta?"));
                                    }
                                    variables.estado = "3";
                            }
                        } else {
                            if (!puedeContinuarConTomaLectura()) return;

                            // Si foto OCR obligatoria y aún no se tomó → lanzar OCR
                            if (fotoOcrObligatoria && !yaTomoFotoOcr) {
                                mensajeT("La foto del medidor es obligatoria.\nSe abrirá la cámara para capturar la lectura.", msgMedio);
                                capturaImagenFotografica();
                                return;
                            }

                            // Si el operario modificó la lectura respecto al OCR → guardar OCR en lecturamodificada1
                            String lecturaIngresada = txtElectura.getText().toString().trim();
                            if (!lecturaOcrCapturada.isEmpty()) {
                                try {
                                    long ocr    = Long.parseLong(lecturaOcrCapturada);
                                    long manual = Long.parseLong(lecturaIngresada);
                                    if (ocr != manual) {
                                        infoRegistroSalida.settablaRegistroSalida_lecturamodificada1(
                                                String.format("%1$10s", lecturaOcrCapturada));
                                    }
                                } catch (NumberFormatException ignored) {}
                            }

                            // Solo marcar yaTomoFotoOcr=true si vino del OCR (foto)
                            // Lectura digitada manualmente debe pasar por validaciones normales
                            if (!lecturaOcrCapturada.isEmpty()) {
                                yaTomoFotoOcr = true;
                                Log.e("INFO","3 - SETEA yaTomoFotoOcr=true (OCR)");
                            } else {
                                yaTomoFotoOcr = false;
                                Log.e("INFO","3 - SETEA yaTomoFotoOcr=false (manual)");
                            }
                            procesarLectura(1, 0, lecturaIngresada, "XY");
                        }
                        //-----------------------------------------------------------
                        if (ventanaConsumo) return;
                    } else
                        mensajeT("Error De Facturacion\n" + "Cliente ya Facturado\n" + "Reimprima o prosiga con el proceso \n" + "de facturacion \n", msgLargo);

                    activaLectorBarras = true;

                    cerrarArchivosFacturacion();
                    txtElectura.setText("");
                    return;
                }
                boolean isDec = false;
                int nroDec = 0;

                for (int i = 0; i < txtElectura.getText().length(); i++) {
                    if (txtElectura.getText().charAt(i) == '.') {
                        isDec = true;
                        txtElectura.setMaxEms(txtElectura.getMaxEms() + 1);
                    }

                    if (isDec && nroDec++ >= 2) {
                        return;
                    }
                }
            }
        }
    }

    // procesos de validacion de las 9 de la mannana con el retorno del falso verdadero
    public boolean yaEnvioFotografiaActual = false;

    private int procesarLectura(int indlectura, int primero, String lecturaact, String causaact) {
        if (!entornoPermiteLiquidar()) {
            return 0;
        }
        try {
            int DebeTomarFotografia = 0;
            yaEnvioFotografiaActual = false;
            int tomacausa = 0;
            variables.estado = "3";
            variables.consumoactual = 0;
            double t2;
            String horaactual;
            int nroRegistros = 0;
            variables.impresoraAnalitica = "";
            tomarLector();
            valfamilia = infoClienteEntrada.gettablaEntradaClientes_nrofamilias().trim();
            if (valfamilia.equals("0") || valfamilia.equals("")) {
                valfamilia = "1";
            }

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-1 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion);

            tomarFechaSistema(medidorSalida.gettablaContadorSalida_FECHALECTURA(), medidorSalida.gettablaContadorSalida_HORALECTURA());
            medidorSalida.settablaContadorSalida_Fechalectura(variables.amd);
            medidorSalida.settablaContadorSalida_HORALECTURA(variables.hm);

            horaactual = medidorSalida.gettablaContadorSalida_HORALECTURA().substring(0, 4);

            if ((parseStringToInteger(horaactual) < 100) || (parseStringToInteger(horaactual) > 2350)) {
                if (variables.espc == 0) {
                }
            }

            if (variables.diasdecobro == 0)
                variables.diasdecobro = 1;

            if (indlectura == 1) {
                if (variables.evaluarConServicio(infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim()) == 0 ||
                        String.format("%1$1s", infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()).equals("1"))// evaluarCargaInstalada(variables.consumoactual) > 0 ||
                {
                    // Ax. esta parte se cambio de lugar (antes de llamar a este metodo)//Buscar cv001
                    if (indicadorManual == 0) //nuevo para cuando se le da automatico si esta en 1
                    {
                            variables.estado = "3";
                    }
                    variables.lactual = 0;
                    variables.nveces = 1;
                    //validar antes no estaba
                    infoClienteSalida.settablaClienteSalida_INDFACTURACION("L");
                    infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
                } else {
                    Log.e("errors", "evaluar registro " + indicadorManual);

                    // Las R y, en la activa, las estacionarias (E) pasan por la critica de bandas de SIEC (evaluarLecturaAnalitica):
                    // a la E se le aplica la regla de PRMDIO x 3 (EvaluadorDesviacion.pruebaPrmdioTres).
                    String lqdaCsmoRegistro = infoRegistroEntrada.gettablaRegistroDeEntrada_LQDA_CSMO().trim();
                    boolean criticaPorBandas = lqdaCsmoRegistro.equals("R") || (lqdaCsmoRegistro.equals("E")
                            && infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("A"));
                    if (!criticaPorBandas) {//estaba en N
                        if (evaluarLecturaRegistro(primero, variables.nveces, variables.lactual, variables.estado, lecturaact, variables.consumoactual) == 0)
                            if (indicadorManual == 0) {// nuevo para cuando se le da automatico si esta en 1
                                Log.e("errors", "evaluar registro1 " + indicadorManual);
                                txtElectura.setText("");
                                txtElectura.setEnabled(true);
                                if (!yaTomoFotoOcr) {
                                    Log.e("errors", "entra al return 0 - yaTomoFotoOcr " +yaTomoFotoOcr);
                                    return 0;
                                }
                            }
                    } else {
                        if (evaluarLecturaAnalitica(primero, variables.nveces, variables.lactual, variables.estado, lecturaact, variables.consumoactual) == 0)
                            if (indicadorManual == 0) {// nuevo para cuando se le da automatico si esta en 1
                                Log.e("errors", "evaluar registro1 " + indicadorManual);
                                txtElectura.setText("");
                                txtElectura.setEnabled(true);
                                if (!yaTomoFotoOcr) {
                                    Log.e("errors", "entra al return 0 - yaTomoFotoOcr " +yaTomoFotoOcr);
                                    return 0;
                                }
                            }
                    }
                    //validar antes no estaba
                    infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
                    infoClienteSalida.settablaClienteSalida_INDFACTURACION("L");
                    //que pasa si quitamos este swiche
                    switch (variables.estado) {
                        case "0":
                            break;
                        case "1":
                            break;
                        case "2":
                        case "6":
                            break;
                        default:
                            break;
                    }
                    variables.nveces++;
                }
                VariablesGlobales.totallecturas++;
                infoRegistroSalida.settablaRegistroSalida_lecturatomada(String.format("%1$10s", parseStringToInteger(lecturaact.trim())).replace(" ", "0"));
                Log.e("error", lecturaact.trim() + " lectura tomada " + infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA());
                infoRegistroSalida.settablaRegistroSalida_leido(variables.estado);
            } else {
                if ((!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals(" ")) && (!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("L"))) {
                    if (indicadorManual == 0) {// nuevo para cuando se le da automatico si esta en 1
                        mensajeT("Error en facturacio\nCuenta ya esta registrada\ncomo facturada", msgLargo);
                        return 0;
                    }
                }

                    if (causaact != null && causaact.equals("XY")) {
                        if (indicadorManual == 0) { // nuevo para cuando se le da automatico si esta en 1
                            mensajeT("Tiene Procesos de Anomalia debe salir", msgLargo);
                            Log.e("errors", "entra al return 1");
                            return 0;
                        }
                    } else {
                        variables.estado = "5";
                        tomacausa = 1;
                    }
                variables.nveces++;
                VariablesGlobales.totallecturas++;
                infoRegistroSalida.settablaRegistroSalida_leido(variables.estado);
            }

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-1.1 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion);

            infoRegistroSalida.settablaRegistroSalida_intentos(("" + variables.nveces).trim());
            tomarFechaSistema(medidorSalida.gettablaContadorSalida_FECHALECTURA(), medidorSalida.gettablaContadorSalida_HORALECTURA());
            infoRegistroSalida.settablaRegistroSalida_fechalectura(variables.amd);
            infoRegistroSalida.settablaRegistroSalida_horalectura(variables.hm);

            medidorSalida.settablaContadorSalida_Fechalectura(variables.amd);
            medidorSalida.settablaContadorSalida_HORALECTURA(variables.hm);

            //nuevo para critica 40 validar
            //nuevo validar para que prevalesca la activa
            nroRegistros = parseStringToInteger(infoMedidorEntrada.gettablaMedidorEntrada_Nroregistros().trim().equals("") ? "0" : infoMedidorEntrada.gettablaMedidorEntrada_Nroregistros().trim());

            if (medidorSalida.gettablaContadorSalida_ESTADOCRITICA().trim().equals("") || (nroRegistros > 1 && infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("A"))) {
                medidorSalida.settablaContadorSalida_ESTADOCRITICA(variables.estado);
            } else {
                if (parseStringToInteger(medidorSalida.gettablaContadorSalida_ESTADOCRITICA().trim()) < 6 || parseStringToInteger(medidorSalida.gettablaContadorSalida_ESTADOCRITICA().trim()) > 8) {
                    medidorSalida.settablaContadorSalida_ESTADOCRITICA(variables.estado);
                }
            }

            Log.e("error", variables.medidoranterior.trim() + " medidores info " + infoMedidorEntrada.gettablaMedidorEntrada_NUMero().trim() + "-");
            if (infoMedidorEntrada.gettablaMedidorEntrada_NUMero().trim().equals(variables.medidoranterior.trim())) {
                medidorSalida.settablaContadorSalida_ULTIMOMEDIDORLEIDO(variables.medidoranterior);
                variables.medidoranterior = infoMedidorEntrada.gettablaMedidorEntrada_NUMero();
            }
            t2 = (Double.parseDouble(variables.hm.substring(0, 2)) * 3600 + Double.parseDouble(variables.hm.substring(2, 4)) * 60 + Double.parseDouble(variables.hm.substring(4, 6)));

            if (variables.ultimotiempo == 1) {
                medidorSalida.settablaContadorSalida_TIEMPO(parseStringToInteger((("30") + "").trim()) + "");
            } else if (variables.ultimotiempo > t2) {
                medidorSalida.settablaContadorSalida_TIEMPO(parseStringToInteger(((variables.ultimotiempo - t2) + "").trim()) + "");
            } else {
                medidorSalida.settablaContadorSalida_TIEMPO(parseStringToInteger(((t2 - variables.ultimotiempo) + "").trim()) + "");
            }

            variables.ultimotiempo = t2;

            if (infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim().equals(""))
                infoClienteSalida.settablaClienteSalida_consumo1("0");

            if (infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim().equals(""))
                infoClienteSalida.settablaClienteSalida_consumo2("0");

            if (infoClienteSalida.gettablaClienteSalida_CONSUMO3().trim().equals(""))
                infoClienteSalida.settablaClienteSalida_consumo3("0");

            if (infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim().equals(""))
                infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("0");

            if (tomacausa == 0) {
                if (infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim().length() == 0)
                    infoRegistroEntrada.settablaRegistroDeEntrada_Factormultipicacion("1");

                if (String.format("%1$1s", infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()).equals("1") &&
                         infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().equals("N")) {//infoRegistroEntrada.getTablaRegistroDeEntrada_critica1().trim().equals("26"))

                    variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-1.2 ;" + getPhoneDate() + "-" + getPhoneHour() +
                            "-" + lecturaact;
                    escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a procesarLiquicadionCortado()");
                    procesarLiquicadionCortado();
                    escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de procesarLiquicadionCortado()");
                } else {
                    infoRegistroSalida.settablaRegistroSalida_consumotomado("" + Math.round(variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim())));
                    variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-1.3 ;" + getPhoneDate() + "-" + getPhoneHour() +
                            "-" + lecturaact;
                    escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a ejecutarSumatoriaConsumoACobrar()");
                    ejecutarSumatoriaConsumoACobrar();
                    escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de ejecutarSumatoriaConsumoACobrar()");
                }
            }

            infoClienteSalida.settablaClienteSalida_LECTOR(String.format("%1$10s", lector));
            infoClienteSalida.settablaClienteSalida_TERMINAL(String.format("%1$15s", terminal));
            infoClienteSalida.settablaClienteSalida_IMPRESORA(String.format("%1$15s", variables.impresoraAnalitica));
            Log.e("error", "escribe 3");
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-1.4 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a escribirTablasSalida()");
            escribirTablasSalida();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de escribirTablasSalida()");
            variables.nveces = 0;

            marcarCritica(android.R.color.transparent);

            if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("")) {
            }

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-1.5 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a evaluarDistancia()");
            evaluarDistancia();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de evaluarDistancia()");

            cod_cuentaUlt_foto = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
            mesUlt_foto = infoClienteEntrada.gettablaEntradaClientes_mes().trim();

            if (infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("2") && (infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT"))) {
                if (!infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E"))

                    if (indicadorManual == 0)

                        if (!yaEnvioFotografiaActual) {
                            yaEnvioFotografiaActual = true;
                            Log.e("error", "entra en este2");
                            DebeTomarFotografia = 1;
                            Log.e("error", "ingresa aqi E2");
                        }
                // nuevo si entra por aqui y es un consumo bajo
            } else {
                // proceso nuevo de novedades fotos para entrega
                // validar nuevo para las anomalias q piden lectura
                // EBSA: foto en todo lo que no sea consumo normal (LEIDO 3) ni consumo bajo (LEIDO 1).
                if (!infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("") ||
                        !(infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("3") || infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("1")) ||

                        !infoRegistroSalida.gettablaRegistroSalida_COMENTARIO1().trim().equals("") ||
                        infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("X")

                ) {
                    // nuevo proceso si la factura es superior al valor indicado se reporta para evaluarlo

                    if (indicadorManual == 0) //nuevo para cuando se le da automatico si esta en 1 no aplica estas opciones
                    {
                        mensajeNovedad = "";

                        if (MODO.equals("")) {
                            if (!yaEnvioFotografiaActual) {
                                yaEnvioFotografiaActual = true;
                                DebeTomarFotografia = 1;
                                Log.e("error", "entra en este3");
                            }
                        }
                        if ((!infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("")
                                && infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("4"))
                                || infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("5")) {
                            //criticada por alto al indicar el consumo muy alto
                            if (fuePromediado == 0)
                                mensajeNovedad = "CONSUMO CON ANOMALIA";
                            else
                                mensajeNovedad = "CONSUMO PROMEDIADO X ALTO";
                        } else if (infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("2"))
                            mensajeNovedad = "CONSUMO CERO";
                        else if (infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("7") || infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("8"))
                            mensajeNovedad = "CONSUMO ALTO";
                        else if (infoRegistroSalida.gettablaRegistroSalida_LEIDO().equals("1"))
                            mensajeNovedad = "CONSUMO BAJO";

                        if (MODO.equals("")) {
                            Log.e("error", "requiere novedad 1 " + String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim()).replace(" ", "0"));
                            if (!String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim()).replace(" ", "0").equals("07")) {
                                if (!terminal.trim().equals("354379550180590") && !terminal.trim().equals("351007491579959") && !terminal.trim().equals("351007492166830")
                                        && !terminal.trim().equals("358767141019390") && !terminal.trim().equals("868995078034487")
                                        && !terminal.trim().equals("868995078034628")
                                ) {
                                    // EBSA no usa novedades: el modulo de Caqueta (ModuloCaptNovLect) ya no se abre.
                                    Log.e("error", "requiere novedad 1 (no aplica EBSA)");
                                }
                            }
                            //se comenta   requierenovedad = 1;
                        }
                    }
                } else
                    // fin e inicio del proceso entrega a certificar
                if (variables.obligafotos.trim().equals("1") )// || infoClienteEntrada.getTablaEntradaClientes_obliganovedad().trim().equals("S")
                    if (MODO.equals("")) {
                        if (!yaEnvioFotografiaActual) {
                            yaEnvioFotografiaActual = true;
                            Log.e("error", "entra en este4");
                            DebeTomarFotografia = 1;
                        }
                    }
            }

            // EBSA: una desviacion (lectura que no es consumo normal ni bajo, sin causal) lleva informe obligatorio
            // antes de la foto, como la causal. Se pide aqui, antes de liquidar y de armar el envio (procesarLectura3),
            // para que el informe salga en REGISTRO.SDA y en lo que se manda al servidor.
            if (requiereInformeDesviacion()) {
                pedirInformeDesviacion(DebeTomarFotografia, lecturaact);
                return 0;
            }
            continuarProcesarLectura(DebeTomarFotografia, lecturaact);
        } catch (NumberFormatException ex) {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ERROR PROCESAR LECTURA-1.8 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion);
            Log.e("error", "Procesar Lectura " + ex.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]procesar lectura( ), " + ex.getMessage());
            mensajeT("Error al Procesar Lectura con anomalias", msgLargo);
            noactforesult = true;

            limpiarMedidores();
            txtElectura.setText("");
        } catch (Exception e) {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ERROR PROCESAR LECTURA-1.9 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion);
            Log.e("error", "Procesar Lectura1 " + e.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]procesar lectura( ). " + e.getMessage());
            mensajeT("Error al Procesar Lectura con anomalias.", msgLargo);
            noactforesult = true;

            limpiarMedidores();
            txtElectura.setText("");
        }
        return (0);
    }

    /**
     * Resto de procesarLectura despues de decidir la foto: foto, tomoLectura, limpiar y procesarLectura2. Se separa
     * para poder pedir antes el informe de la desviacion (dialogo asincrono) y seguir cuando el tecnico lo acepta.
     */
    private void continuarProcesarLectura(int DebeTomarFotografia, String lecturaact) {
        try {
            if (DebeTomarFotografia == 1 && causalSinFoto()) {
                // Bloque D: la causal tiene "Obliga fotografia" = No en la web (CAUSA_NL.TXT).
                DebeTomarFotografia = 0;
                escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";CAUSAL SIN FOTO;" + getPhoneDate() + "-" + getPhoneHour()
                        + ";causal=" + infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
            }
            if (DebeTomarFotografia == 1) {
                yaTomoFotoOcr = true;
                Log.e("INFO","4 - SETEA EL VALOR DE yaTomoFotoOcr: " + yaTomoFotoOcr);
                // Sin excepcion por IMEI: todas las terminales toman la foto (antes 6 IMEI de prueba se la saltaban).
                MetodoFoto metodo = metodoFotoCuentaActual();
                if (metodo == null) {
                    exigirFotoCuentaActual("lectura con foto obligatoria");
                    ejecutarProcesoDeFoto(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_mes().trim(), 1, tipoFotoDigital, 1, "", 1);
                } else {
                    iniciarMetodoFoto(metodo);
                }
            }
            variableTomarDatosLectura = true;

            //nuevo
            variables.totalregistrosleidos++;

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-1.6 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a tomoLectura()");
            tomoLectura();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de tomoLectura()");

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-1.7 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a limpiarMedidores()");
            limpiarMedidores();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de limpiarMedidores()");
            procesarLectura2();
        } catch (Exception e) {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ERROR PROCESAR LECTURA-1.10 ;" + getPhoneDate() + "-" + getPhoneHour() +
                    "-" + lecturaact;
            escribeResumenTiempo(variableResumenLiquidacion);
            Log.e("error", "Procesar Lectura (continuacion) " + e.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]continuarProcesarLectura() " + e.getMessage());
            mensajeT("Error al Procesar Lectura con anomalias.", msgLargo);
            noactforesult = true;

            limpiarMedidores();
            txtElectura.setText("");
        }
    }

    /**
     * Desviacion en toma manual: hay lectura con critica distinta de normal (3) y bajo (1), sin causal del tecnico.
     * La causal 18 automatica (consumo alto o negativa/giro cobrados por promedio) cuenta como desviacion: lleva informe.
     */
    private boolean requiereInformeDesviacion() {
        if (indicadorManual != 0 || !MODO.equals("")) return false;
        if (!infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("") && !causal18Automatica()) return false;
        String leido = infoRegistroSalida.gettablaRegistroSalida_LEIDO().trim();
        return !leido.isEmpty() && !leido.equals("3") && !leido.equals("1");
    }

    private static String descripcionDesviacion(String leido) {
        switch (leido.trim()) {
            case "2": return "CONSUMO IGUAL / CERO";
            case "7": return "CONSUMO ALTO";
            case "8": return "LECTURA NEGATIVA / GIRO";
            default:  return "DESVIACION " + leido.trim();
        }
    }

    /**
     * Informe de la desviacion: obligatorio. Cancelar no deja seguir (la lectura ya quedo grabada): vuelve a pedirlo.
     * Al aceptar se graba en el registro actual y sigue el proceso normal (foto, liquidacion, impresion, envio).
     */
    private void pedirInformeDesviacion(final int debeTomarFotografia, final String lecturaact) {
        final int registro = VariablesGlobales.registroactual;
        final String leido = infoRegistroSalida.gettablaRegistroSalida_LEIDO().trim();
        String etiqueta = descripcionDesviacion(leido) + " - lectura " + lecturaact.trim();
        dialogoEnCurso = true;
        DialogoInforme.mostrar(this, "Informe de la desviacion", etiqueta, new DialogoInforme.Callback() {
            @Override
            public void alAceptar(String informe) {
                dialogoEnCurso = false;
                abrirArchivosDeFacturacion();
                infoRegistroSalida.settablaRegistroSalida_informe(informe);
                infoRegistroSalida.escribir_TablaRegistroSalida(registro);
                escribeResumenTiempo("Informe desviacion " + leido + ": " + informe + "|" + registro);
                continuarProcesarLectura(debeTomarFotografia, lecturaact);
                cerrarArchivosSiNoHayPendiente();
            }

            @Override
            public void alCancelar() {
                dialogoEnCurso = false;
                mensajeT("El informe es obligatorio en las desviaciones", msgMedio);
                pedirInformeDesviacion(debeTomarFotografia, lecturaact);
            }
        });
    }

    private int procesarLectura2() {
        try {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-2_1 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion);
            long resultado = 0;
            if (requierenovedad == 1) {
                Log.e("error", "novedad 4");
                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-2_2 ;" + getPhoneDate() + "-" + getPhoneHour();
                escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a adicionarNovedad()");
                if (!terminal.trim().equals("354379550180590") && !terminal.trim().equals("351007491579959") && !terminal.trim().equals("351007492166830")
                        && !terminal.trim().equals("358767141019390") && !terminal.trim().equals("868995078034487")
                        && !terminal.trim().equals("868995078034628")
                ) {
                    // EBSA no usa novedades: el modulo de Caqueta (ModuloCaptNovLect) ya no se abre.
                }
                escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de adicionarNovedad()");
            }
            requierenovedad = 0;

            //nueva variable validar y quita en caso de ser necesario
            validarCausaAR = true;

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-2_3 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a validarEstadoCliente()");

            resultado = validarEstadoCliente(variables.clienteactual, false, "L");
            variableTomarDatosLectura = false;

            if (resultado == 0 || infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E")) {
                if (!infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("")) {
                    //se comenta   fotoynovedad = true;
                }

                valorLeidoFactura = "0";
                VariablesGlobales.totalprediosleidos++;

                File archivoValidador = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/VALIDADORIMPRESION.SDA");

                if (archivoValidador.exists()) {
                    archivoValidador.delete();
                }

                try {
                    RandomAccessFile rFile = new RandomAccessFile(archivoValidador, "rw");
                    rFile.writeBytes(infoClienteEntrada.gettablaEntradaClientes_Cuenta() + ";" + String.format("%1$6s", ("" + VariablesGlobales.registroactual).trim()));
                    rFile.getFD().sync(); // que un apagon no lo deje en ceros
                    rFile.close();
                } catch (IOException ioe) {
                    try {
                        if (archivoValidador.exists())
                            archivoValidador.delete();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                fuePromediado = 0;

                if (!infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("L") && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("N")
                        && !infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E") && !nombreRuta().equals("9999999")) {
                    if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) > 0 && Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) > 0) {
                        if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) < Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) / 2) {
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()))));
                        } else {
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) - ((parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) / 2)) + parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()))));
                        }
                    } else {
                        if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT")) {
                            int ConsumoAcumulado=0;//esto etass de pensarlo bien si acumula y suma o si solo se usan para las direc
                            if (!infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal().trim().equals(""))
                            {
                                ConsumoAcumulado = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal().trim());
                            }
                            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + (parseStringToInteger(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) + ConsumoAcumulado));
                        } else {
                        }
                    }

                    //validar nuevo
                    Log.e("errora", "comentario" + infoRegistroSalida.gettablaRegistroSalida_COMENTARIO1().trim() + "-");
                    if (!infoRegistroSalida.gettablaRegistroSalida_COMENTARIO1().trim().equals("")) {
                        infoRegistroSalida.settablaRegistroSalida_causadenolectura(infoRegistroSalida.gettablaRegistroSalida_COMENTARIO1());
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";procesarLectura2;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + "procesarLectura2: Posicion Actual|" + VariablesGlobales.registroactual);
                        infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                    }

                    infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);

                    if (infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim().equals("IC") || infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim().equals("MC")) {
                        leerInformacionUsuario(3);
                        nroContador1 = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador();
                        TipoEnergia1 = infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia();
                        idContador1 = infoRegistroSalida.gettablaRegistroSalida_CONSECUTIVO();
                        lecturaTomada1 = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA();
                        causadenolectura1 = String.format("%1$2s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
                        intentos1 = infoRegistroSalida.gettablaRegistroSalida_INTENTOS();
                        lecturaModificada11 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim());
                        lecturaModificada21 = String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim());
                        digitos1 = String.format("%1$1s", infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim());
                        criticaPDA1 = infoRegistroSalida.gettablaRegistroSalida_LEIDO();
                        lecturaAnterior1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior();

                        if (indicadorManual == 0) {
                            mensajeT("ESTA CUENTA ES MACRO MEDIDA NO SE GENERA LIQUIDACION NI FACTURA", msgLargo);
                        }

                        nroContador2 = "";
                        idContador2 = "";
                        lecturaTomada2 = "";
                        causadenolectura2 = "";
                        intentos2 = "";
                        lecturaModificada12 = "";
                        lecturaModificada22 = "";
                        digitos2 = "";
                        criticaPDA2 = "";
                        lecturaAnterior2 = "";

                        nroContador3 = "";
                        idContador3 = "";
                        lecturaTomada3 = "";
                        causadenolectura3 = "";
                        intentos3 = "";
                        lecturaModificada13 = "";
                        lecturaModificada23 = "";
                        digitos3 = "";
                        criticaPDA3 = "";
                        lecturaAnterior3 = "";

                        nroContador4 = "";
                        idContador4 = "";
                        lecturaTomada4 = "";
                        causadenolectura4 = "";
                        intentos4 = "";
                        lecturaModificada14 = "";
                        lecturaModificada24 = "";
                        digitos4 = "";
                        criticaPDA4 = "";
                        lecturaAnterior4 = "";
                    } else {
                        Log.e("error", "entra a tratar de imprimir ");
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-2_4 ;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a procesoDeLiquidacionEImpresion()");
                        procesoDeLiquidacionEImpresion(0);
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de procesoDeLiquidacionEImpresion()");
                    }
                }

                Log.e("errors", "entra al return 2");
                if (ventanaConsumo) return (0);
                procesarLectura3();//procesarlectura2
            } else {
                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-2_5 else;" + getPhoneDate() + "-" + getPhoneHour();
                escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a visualizarInformacionCliente() registro actual: " + resultado);

                VariablesGlobales.registroactual = (int) (resultado); //[Ma] podria perderse aqui?
                leerInformacionUsuario(1);
                if (VariablesGlobales.totalprediosleidos == infoClienteEntrada.getTotal_TablaEntradaClientes()) {
                    mensajeT("BBB. Proceso de Lecturas concluido", msgLargo);
                    visualizarInformacionCliente(3);
                } else
                    visualizarInformacionCliente(0);
            }
        } catch (NumberFormatException ex) {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ERROR PROCESAR LECTURA-2_6 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion);
            Log.e("error", "procesarlectura2 1 " + ex.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]procesar lectura2(), " + ex.getMessage());
            mensajeT("Error Procesar Lectura, con anomalias", msgLargo);
            noactforesult = true;
            ventanaConsumo = false;
            fotoynovedad = false;
        } catch (Exception e) {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ERROR PROCESAR LECTURA-2.7;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion);
            Log.e("error", "procesarlectura2 2 " + e.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]procesar lectura2() " + e.getMessage());
            mensajeT("Error Procesar Lectura, con anomalias", msgLargo);
            noactforesult = true;
            ventanaConsumo = false;
            fotoynovedad = false;
        }
        limpiarMedidores();
        if (indicadorManual == 0) {
            txtElectura.setText("");
        }
        return (0);
    }

    /**
     * Solo las cuentas a las que la analitica les puso la causal 18 automatica (consumo alto cobrado por promedio, 003):
     * toma manual, factura impresa de esta cuenta y aun sin verificar. Decision de EBSA del 20-oct.
     */
    private boolean requiereVerificarConsumoImpreso() {
        if (indicadorManual != 0 || !MODO.equals("")) return false;
        String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        if (cuenta.isEmpty() || cuenta.equals(cuentaConsumoVerificada) || !cuenta.equals(cuentaConsumoImpreso) || consumoImpreso < 0) return false;
        if (!infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals("F")) return false;
        return causal18Automatica();
    }

    /** Causal 18 que pone ejecutarSumatoriaConsumoACobrar con la analitica 003; no la que elige el tecnico. */
    private boolean causal18Automatica() {
        if (!AnomaliaDeNoLectura.normalizarCodigo(infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA()).equals("18")) return false;
        return infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().trim().equals("003")
                || infoClienteSalida.gettablaClienteSalida_IMPRESORA().trim().equals("CONS. ALTO DV3");
    }

    /**
     * Pide el "Total Consumo" impreso. Si coincide sigue; si no, hasta {@link #INTENTOS_CONSUMO_IMPRESO} intentos y luego
     * sigue con la lectura marcada para revision (VCONS en descanomalia + LOGEVENTOS). No se puede cerrar sin responder.
     */
    private void pedirConsumoImpreso(final int intento) {
        final String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        LinearLayout contenedor = DialogosLectura.cuerpo(this);
        String medidorConsumo = "";
        try {
            medidorConsumo = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim();
        } catch (Exception ignored) {
        }
        DialogosLectura.contexto(contenedor, DialogosLectura.lineaCliente(cuenta, medidorConsumo), null);
        DialogosLectura.texto(contenedor, "Busque en la factura que acaba de salir el renglón «Total consumo» y digite ese número.");
        final EditText campo = DialogosLectura.campo(contenedor, "Total consumo (kWh)", false, "kWh",
                android.text.InputType.TYPE_CLASS_NUMBER, 9);
        DialogosLectura.textoLado(campo, "Intento " + intento + " de " + INTENTOS_CONSUMO_IMPRESO);
        if (intento > 1) {
            // El intento anterior no coincidio (el aviso tambien sale como mensaje).
            DialogosLectura.mostrarError(campo, "El consumo no coincide con la factura. Revise el número e intente de nuevo.");
        }
        DialogosLectura.nota(contenedor, "Si no coincide en " + INTENTOS_CONSUMO_IMPRESO
                + " intentos, la lectura queda marcada para revisión y puede seguir con el siguiente cliente.");

        dialogoEnCurso = true;
        DialogosLectura.builder(this)
                .setTitle("Verifique el consumo impreso")
                .setView(DialogosLectura.desplazable(contenedor))
                .setCancelable(false)
                .setPositiveButton("Verificar consumo", (d, w) -> {
                    dialogoEnCurso = false;
                    long digitado;
                    try {
                        digitado = Long.parseLong(campo.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        digitado = Long.MIN_VALUE;
                    }
                    if (digitado == consumoImpreso) {
                        cuentaConsumoVerificada = cuenta;
                        escribeResumenTiempo(cuenta + ";Consumo impreso verificado " + consumoImpreso + " intento " + intento);
                        abrirArchivosDeFacturacion();
                        procesarLectura3();
                        cerrarArchivosSiNoHayPendiente();
                    } else if (intento < INTENTOS_CONSUMO_IMPRESO) {
                        mensajeT("El consumo no coincide con la factura. Revise e intente de nuevo", msgMedio);
                        pedirConsumoImpreso(intento + 1);
                    } else {
                        cuentaConsumoVerificada = cuenta;
                        cuentaConsumoNoVerificado = cuenta;
                        utils.Log(logfile, "[MenuDeLiquidacion] Consumo impreso NO verificado cuenta " + cuenta
                                + " impreso " + consumoImpreso + " ultimo digitado " + campo.getText().toString().trim());
                        escribeResumenTiempo(cuenta + ";Consumo impreso NO verificado (" + INTENTOS_CONSUMO_IMPRESO + " intentos)");
                        mensajeT("No coincidio en " + INTENTOS_CONSUMO_IMPRESO + " intentos: la lectura queda marcada para revision", msgLargo);
                        abrirArchivosDeFacturacion();
                        procesarLectura3();
                        cerrarArchivosSiNoHayPendiente();
                    }
                })
                .show();
    }

    private int procesarLectura3() {
        // EBSA: en consumo alto con factura impresa, el tecnico digita el "Total Consumo" que salio en la factura antes
        // de seguir. Se hace aqui, antes de armar el envio, para que una verificacion fallida salga marcada (VCONS).
        if (requiereVerificarConsumoImpreso()) {
            pedirConsumoImpreso(1);
            return 0;
        }
        try {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + "  Entra a procesarLectura3");

            variables.ultimoregistro = VariablesGlobales.registroactual;
            Log.e("error", " registro.1.0. " + variables.ultimoregistro);

            verificaBarrasCuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
            if (indicadorManual == 0) {
                if (VariablesGlobales.habilitadaimpresora != 0) {
                    if (infoClienteEntrada.gettablaEntradaClientes_tipoultimopago().trim().equals("R")) { //Ax: si es rural activar lector de codigo de barras
                        verificaBarras = true;
                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a startBarCodeReader()");
                        startBarCodeReader(false, infoRegistroSalida.gettablaRegistroSalida_NROCONTADOR());
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de startBarCodeReader()");
                    }
                }
                // Bloque D: foto de la factura recien impresa si la metodologia de la causal o critica la pide.
                exigirFacturaMetodo();
                // Muestra de control (~5 %): foto de la factura o su codigo de barras antes de pasar al siguiente.
                exigirMuestraFactura();
            }

            //Proceso de foto y anomalia que viene desde  procesoDeLiquidacionEImpresion
            if (fotoynovedad) {
                if (indicadorManual == 0) {
                    fotoynovedad = false;
                    Log.e("error", "novedad 5");
                    variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();

                    escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a adicionarNovedad()");
                    if (!terminal.trim().equals("354379550180590") && !terminal.trim().equals("351007491579959") && !terminal.trim().equals("351007492166830")
                            && !terminal.trim().equals("358767141019390") && !terminal.trim().equals("868995078034487")
                            && !terminal.trim().equals("868995078034628")
                    ) {
                        // EBSA no usa novedades: el modulo de Caqueta (ModuloCaptNovLect) ya no se abre.
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de adicionarNovedad()");
                    }
                    cod_cuentaUlt_foto = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
                    mesUlt_foto = infoClienteEntrada.gettablaEntradaClientes_mes().trim();
                    if (!yaEnvioFotografiaActual) {
                        yaEnvioFotografiaActual = true;
                        yaTomoFotoOcr = true;
                        Log.e("INFO","5 - SETEA EL VALOR DE yaTomoFotoOcr: " + yaTomoFotoOcr);
                        Log.e("error", "entra en este5");

                        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a ejecutarProcesoDeFoto()");

                        // Sin excepcion por IMEI: todas las terminales toman la foto.
                        exigirFotoCuentaActual("anomalia con foto");
                        ejecutarProcesoDeFoto(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_mes().trim(), 1, tipoFotoDigital, 0, "", 1);

                        escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de ejecutarProcesoDeFoto()");
                    }
                }
            } else {
                if (VariablesGlobales.obligafotos.trim().equals("1") || infoClienteEntrada.gettablaEntradaClientes_tipoultimopago().trim().equals("R")) {
                    if (indicadorManual == 0)
                        Log.e("error", "entra aqui 6.o");
                }
            }
            //--------------------------------------------------------------------------
            File archivoValidador = new File(VariablesGlobales.directorioactual + "/DatosDeSalida/ValidadorImpresion.SDA");

            apuntadortarifaCT = 0;
            apuntadortarifareactiva = 0;
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a limpiarMedidores()");
            limpiarMedidores();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de limpiarMedidores()");

            validarEstadoCliente(variables.clienteactual, true, "L");

            String fechalectura = "";
            String altitudReportada = "";

            if (VariablesGlobales.coorTempLatitud.trim().equals("")) {
                VariablesGlobales.coorTempLatitud = "0.0";
            }
            if (VariablesGlobales.coorTempLongitud.trim().equals("")) {
                VariablesGlobales.coorTempLongitud = "0.0";
            }

            if (VariablesGlobales.coorTempLongitud.length() > 16) {
                VariablesGlobales.coorTempLongitud = VariablesGlobales.coorTempLongitud.substring(0, 16);
            }
            if (VariablesGlobales.coorTempLatitud.length() > 16) {
                VariablesGlobales.coorTempLatitud = VariablesGlobales.coorTempLatitud.substring(0, 16);
            }
            if (!infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().trim().equals("")) {//Axx: revisar esto!
                fechalectura = infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().substring(6, 8) + "/" +
                        infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().substring(4, 6) + "/" +
                        infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().substring(0, 4) + " " +
                        infoRegistroSalida.gettablaRegistroSalida_HORALECTURA().substring(0, 2) + ":" +
                        infoRegistroSalida.gettablaRegistroSalida_HORALECTURA().substring(2, 4) + ":" +
                        infoRegistroSalida.gettablaRegistroSalida_HORALECTURA().substring(4, 6);
            } else {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(FechaTrabajo.hoy());

                String dia = calendar.get(Calendar.DAY_OF_MONTH) + "";
                String anno = calendar.get(Calendar.YEAR) + "";
                String mes = (calendar.get(Calendar.MONTH) + 1) + "";
                String hora = calendar.get(Calendar.HOUR) + "";
                String min = calendar.get(Calendar.MINUTE) + "";
                String sec = calendar.get(Calendar.SECOND) + "";

                dia = String.format("%1$2s", dia).replace(" ", "0");
                anno = String.format("%1$4s", anno).replace(" ", "0");
                mes = String.format("%1$2s", mes).replace(" ", "0");
                hora = String.format("%1$2s", hora).replace(" ", "0");
                min = String.format("%1$2s", min).replace(" ", "0");
                sec = String.format("%1$2s", sec).replace(" ", "0");

                fechalectura = dia + "/" + mes + "/" + anno + " " + hora + ":" + min + ":" + sec;
            }

            if (altitudReportadaGPS.trim().length() > 11) {
                altitudReportada = altitudReportadaGPS.trim().substring(0, 11);
            } else {
                altitudReportada = altitudReportadaGPS.trim();
            }

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a crea CUENTASGPS()");
            //**** CUENTASGPS.SDA arma_cuentasGps:  [0] año ,[1] mes ,[2] contador [3] medidor  ,[4] cuenta,[5] ciclo
            if (indicadorManual == 0) {
                try {
                    escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a crea CUENTASGPS()");
                    String texto = String.format("%1$9s", infoClienteSalida.gettablaClienteSalida_CUENTA()) + ";" +
                            String.format("%1$20s", VariablesGlobales.coorTempLatitud) + ";" +
                            String.format("%1$20s", VariablesGlobales.coorTempLongitud) + ";" +
                            String.format("%1$2s", numeroDeSatelitesGPS.trim()) + ";" +
                            variables.amd + ";" +
                            variables.hm + ";" +
                            String.format("%1$-19s", fechalectura) + ";" +
                            String.format("%1$-12s", altitudReportada) + ";" +
                            String.format("%1$-3s", arma_cuentasGps[5]) + ";" +
                            arma_cuentasGps[0] + ";" +
                            String.format("%1$2s", arma_cuentasGps[1].trim()).replace(" ", "0") + ";" +
                            String.format("%1$-5s", infoRegistroSalida.gettablaRegistroSalida_CLIENTE()) + ";" +
                            String.format("%1$-16s", Ciclo + Municipio + Seccion + Division) + ";" +
                            String.format("%1$11s", lector.trim()) + ";" +
                            String.format("%1$12s", infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA()) + ";" +
                            String.format("%1$3s", infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA()) + ";" +
                            String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_CONSUMOTOMADO()) + ";" +
                            String.format("%1$30s", infoRegistroSalida.gettablaRegistroSalida_INFORME()) + ";" +
                            String.format("%1$1s", infoRegistroSalida.gettablaRegistroSalida_INTENTOS()) + ";" +
                            String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1()) + ";" +
                            String.format("%1$10s", infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2()) + ";" +
                            String.format("%1$1s", infoRegistroSalida.gettablaRegistroSalida_LEIDO()) + ";" +
                            String.format("%1$10s", infoClienteSalida.gettablaClienteSalida_VALORFACTURADO()) + ";" +
                            String.format("%1$10s", infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA()) + ";" +
                            String.format("%1$10s", infoClienteSalida.getTablaClienteSalida_CONSUMOFACTURADO()) + ";" +
                            String.format("%1$10s", infoClienteSalida.gettablaClienteSalida_CONSUMO2()) + ";" +
                            String.format("%1$-95s", " ") + ";" +
                            "X" + ";\r\n";

                    File file = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CUENTASGPS.SDA");

                    if (!file.exists()) {
                        file.createNewFile();
                    }
                    RandomAccessFile writer = new RandomAccessFile(file, "rw");
                    writer.seek(writer.length());
                    writer.writeBytes(texto);
                    writer.close();

                    escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de crea CUENTASGPS()");
                } catch (Exception ex) {
                    utils.Log(logfile, "[MenuDeLiquidacion]CUENTASGPS() " + ex.getMessage());
                }
            }

            //****
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a guardarEnvioGPRSNuevo()");
            guardarEnvioGPRSNuevo(1);
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de guardarEnvioGPRSNuevo()");

            if (indicadorManual == 0) {
                // Antes: copia completa de CO_COBRO.SDA (5-17 MB) a CO_COBROHILOS.SDA en cada factura, en el
                // hilo UI. El hilo de envio ahora lee CO_COBRO.SDA en solo lectura (EnviarAlServidorFacturacion).
                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
                escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a envioFacturacionHilos()");
                envioFacturacionHilos();
                escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de envioFacturacionHilos()");
            }

            limpiarMedidores();

            // Paso del recorrido (secuencia) y "ultimo medidor leido" persistente para la proxima cuenta.
            registrarSecuenciaLectura();
            ULTIMOMEDIDORLEIDO = secuencia().ultimoMedidor();
            ultimaMARCALEIDO = infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA();

            variables.impresora = "   ";
            ultimaCriticaLectura = "  ";
            VariablesGlobales.ultimaNovedad = "0000";
            valor_energia = "0";
            valor_alumbradopublico = "0";

            if (archivoValidador.exists()) { // nuevo proceso de borrado si se imprimio lo ultimo
                archivoValidador.delete();
            }

            if (VariablesGlobales.totalprediosleidos >= 10) {
                try {
                    File archivoLeidos = new File(VariablesGlobales.directorioactual + "/DatosDeEntrada/LeyoMasDe10.TXT");
                    if (!archivoLeidos.exists()) {
                        RandomAccessFile rFile = new RandomAccessFile(archivoLeidos, "rw");
                        rFile.writeBytes(getPhoneDate());
                        rFile.close();
                    }
                } catch (Exception e) {
                }
            }

            //aqui nuevo metodo para validar
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
            //------------------------------

            // se incluye un nuevo metodo para certificar los cleintes con postales
            if (VariablesGlobales.tipoDeRuta.equals("E") || VariablesGlobales.tipoDeRuta.equals("F")) {
                if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("P") && !nombreRuta().equals("9999999")) {
                    if (indicadorManual == 0) ejecutarCertificacion(0);
                }
            }

            if (indicadorManual == 0) {
                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
                escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a GuardarBackup()");
                GuardarBackup();
                escribeResumenTiempo(variableResumenLiquidacion + " " + " Fin de GuardarBackup()");
            }

            boolean sinFactura = facturaNoImpresaPorTecnico;
            facturaNoImpresaPorTecnico = false;
            if (sinFactura && debeEntregarCarta() && indicadorManual == 0) {
                escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";CARTA NO SE ENTREGA: el tecnico no imprimio la factura;"
                        + getPhoneDate() + "-" + getPhoneHour());
            } else if (debeEntregarCarta() && indicadorManual == 0) {
                entrega_carta = 1;
                variableResumenLiquidacion = "Entra a entregar carta por" + infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2() + "||" + infoClienteSalida.gettablaClienteSalida_IMPRESORA().trim();
                escribeResumenTiempo(variableResumenLiquidacion);
            }
            variableResumenLiquidacion = "----------------------------------------------------------------------------------";
            escribeResumenTiempo(variableResumenLiquidacion);
            /* AQUI ES DONDE CAMBIA DE CLIENTE*/
            if (entrega_carta == 0) {
                if ((variables.direcciondelectura == variables.haciaadelante)) {
                    if (avanzarRegistro() == 0) {
                        retrocedeRegistro();
                    }
                } else {
                    if (retrocedeRegistro() == 0) {
                        avanzarRegistro();
                    }
                }

                variables.numdigitos = 0;

                if (indicadorManual == 0) {
                    if (VariablesGlobales.totalprediosleidos == infoClienteEntrada.getTotal_TablaEntradaClientes()) {
                        mensajeT("AAA. Proceso de Lecturas concluido ", msgLargo);
                        visualizarInformacionCliente(3);
                    } else
                        visualizarInformacionCliente(0);
                }
            } else {
                mensajeAdmCnf(MenuDeLiquidacion.this, "Entregue la carta al usuario antes de seguir.", "Entregar carta al usuario", 1);
                imprimirLabelRetencion();
            }
            //----------------------------------------------------------------------------------
        } catch (NumberFormatException ex) {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ERROR PROCESAR LECTURA-3 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion);
            Log.e("error", "procesarlectura3 1 " + ex.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]procesar lectura3(), " + ex.getMessage());
            mensajeT("Error Procesar Lectura, con anomalias", msgLargo);
            noactforesult = true;
        } catch (Exception e) {
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ERROR PROCESAR LECTURA-3.1 ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion);
            Log.e("error", "procesarlectura3 2 " + e.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]procesar lectura3() " + e.getMessage());
            mensajeT("Error Procesar Lectura, con anomalias", msgLargo);
            noactforesult = true;
        }

        return (0);
    }

    //Ax: Devuelve double de String para evitar tanto try cacth en el codigo
    public double parseStringToDouble(String x) {
        try {
            double y = Double.parseDouble(x.trim().replace(",", "."));
            return y;
        } catch (NumberFormatException e) {
            utils.Log(logfile, "[MenuDeLiquidacion]parseStringToDouble: " + e.getMessage());
            throw new RuntimeException("Error.Double parseo " + x);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]parseStringToDouble: " + e.getMessage());
            throw new RuntimeException("Error.Double parseo " + x);
        }
    }

    //Ax: Devuelve entero de String para evitar tanto try cacth en el codigo (todo, usar en utils ya esta)
    public int parseStringToInteger(String x) {
        try {
            if (x.contains(".")) {
                int y = (int) parseStringToDouble(x);
                return y;
            }
            int y = Integer.parseInt(x.trim());
            return y;
        } catch (NumberFormatException e) {
            Log.e("error", "error parseo1 " + e.getMessage());
            utils.Log(logfile, x + " [MenuDeLiquidacion].parseStringToInteger1: " + e.getMessage());
            throw new RuntimeException("Error.Integer parseo " + x);
        } catch (Exception e) {
            Log.e("error", "error parseo2 " + e.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion]parseStringToInteger2: " + e.getMessage());
            throw new RuntimeException("Error.Integer parseo " + x);
        }
    }

    private int retrocedeRegistro() {
        int conFotoPendiente = navegacionConFotoPendiente(FotoObligatoria.AVANCE_ATRAS);
        if (conFotoPendiente >= 0) return conFotoPendiente;
        int tmpreg = VariablesGlobales.registroactual - 1;
        code.setLength(0);
        yaimprimioRetiene = false;
        yaTomoFotoOcr = false;
        Log.e("INFO","6 - SETEA EL VALOR DE yaTomoFotoOcr: " + yaTomoFotoOcr);
        lecturaOcrCapturada = "";
        fotoOcrObligatoria  = false;
        resetValidacionUbicacion();
        LeyoActiva = 0;
        ContadorFoto = 0;
        variables.direcciondelectura = variables.haciaatras;
        variables.lactual = 0;
        variables.consumoactual = 0;
        variables.nveces = 0;
        marcarCritica(android.R.color.transparent);

        while (tmpreg > 0) {
            if (validarEstadoRegistro(tmpreg, "L") == 0) {
                VariablesGlobales.registroactual = tmpreg;
                leerInformacionUsuario(1);
                txtElectura.setEnabled(true);
                marcarLlegada(SecuenciaCampo.LLEGADA_ANTERIOR);
                return 1;
            }
            tmpreg--;
        }
        txtElectura.setEnabled(true);
        leerInformacionUsuario(1);
        return 0;
    }

    private int avanzarRegistro() {
        int conFotoPendiente = navegacionConFotoPendiente(FotoObligatoria.AVANCE_ADELANTE);
        if (conFotoPendiente >= 0) return conFotoPendiente;
        int tmpreg = VariablesGlobales.registroactual + 1;
        code.setLength(0);
        ContadorFoto = 0;
        LeyoActiva = 0;
        yaimprimioRetiene = false;
        yaTomoFotoOcr = false;
        Log.e("INFO","7 - SETEA EL VALOR DE yaTomoFotoOcr: " + yaTomoFotoOcr);
        lecturaOcrCapturada = "";
        fotoOcrObligatoria  = false;
        resetValidacionUbicacion();
        variables.direcciondelectura = variables.haciaadelante;
        variables.lactual = 0;
        variables.consumoactual = 0;
        marcarCritica(android.R.color.transparent);
        variables.nveces = 0;
        variables.cactual = 0;
        while (tmpreg <= infoRegistroEntrada.getTotal_TablaRegistroDeEntrada()) {
            Log.e("error", "avanza registro a " + tmpreg);
            if (validarEstadoRegistro(tmpreg, "L") == 0) {
                VariablesGlobales.registroactual = tmpreg;
                leerInformacionUsuario(1);
                if (indicadorManual == 0) {
                    txtElectura.setEnabled(true);
                }
                marcarLlegada(SecuenciaCampo.LLEGADA_SIGUIENTE);
                return (1);
            }
            ++tmpreg;
        }
        if (indicadorManual == 0) {
            txtElectura.setEnabled(true);
        }
        return (0);
    }

    public void ejecutarCertificacion(int tipo) {
        if (tipo == 0) {
            Bundle bundlei = new Bundle();
            bundlei.putString("ciclo", infoClienteEntrada.gettablaEntradaClientes_Ciclo());
            bundlei.putString("cuenta", infoClienteEntrada.gettablaEntradaClientes_Cuenta());
            bundlei.putString("mes", infoClienteEntrada.gettablaEntradaClientes_mes());
            bundlei.putString("anio", infoClienteEntrada.gettablaEntradaClientes_anio());
            bundlei.putString("nombre", infoClienteEntrada.gettablaEntradaClientes_Nombre());
            bundlei.putString("direccion", infoClienteEntrada.gettablaEntradaClientes_Direccion());
            bundlei.putString("lector", lector);
            bundlei.putString("Certificado", "Certificado");
            bundlei.putString("directorioactual", VariablesGlobales.directorioactual);
            bundlei.putString("cedula", infoClienteEntrada.gettablaEntradaClientes_Nitocedula());

            Intent i = new Intent(this, ModuloAdicionarCertificado.class);
            i.putExtras(bundlei);
            startActivityForResult(i, ADICINCERTIFCAD_REQUEST_CODE);
        }
    }

    private void guardarEnvioGPRS(int i) {
        colectorLiquidacion.descartar();
        try {
            guardarEnvioGPRSRegistradores();
        } finally {
            encolarLiquidacion();
        }
    }

    private void guardarEnvioGPRSRegistradores() {
        if (!nroContador1.trim().equals("")) {
            guardarDatosAEnviarNuevo(nroContador1, idContador1, lecturaTomada1, causadenolectura1, nrocontadordb, lecturaModificada11,
                    lecturaModificada21, digitos1, criticaPDA1,
                    lecturaAnterior1, misenvios.total_EnvioGPS, TipoEnergia1);//, infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida1);
        }

        if (!nroContador2.trim().equals("")) {
            guardarDatosAEnviarNuevo(nroContador2, idContador2, lecturaTomada2, causadenolectura2, nrocontadordb, lecturaModificada12,
                    lecturaModificada22, digitos2, criticaPDA2,
                    lecturaAnterior2, misenvios.total_EnvioGPS,TipoEnergia1 );//, infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida2);
        }

        if (!nroContador3.trim().equals("")) {
            guardarDatosAEnviarNuevo(nroContador3, idContador3, lecturaTomada3, causadenolectura3, nrocontadordb, lecturaModificada13,
                    lecturaModificada23, digitos3, criticaPDA3,
                    lecturaAnterior3, misenvios.total_EnvioGPS, TipoEnergia1);//, infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida3);
        }
        if (!nroContador4.trim().equals("")) {
            guardarDatosAEnviarNuevo(nroContador4, idContador4, lecturaTomada4, causadenolectura4, nrocontadordb, lecturaModificada14,
                    lecturaModificada24, digitos4, criticaPDA4,
                    lecturaAnterior4, misenvios.total_EnvioGPS, TipoEnergia1);//, infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida4);
        }
    }

    private void guardarEnvioGPRSNuevo(int procedimiento) {
        colectorLiquidacion.descartar();
        try {
            if (!nroContador1.trim().equals("")) {
                guardarDatosAEnviarNuevo(nroContador1, idContador1, lecturaTomada1, causadenolectura1,
                        nrocontadordb, lecturaModificada11, lecturaModificada21, digitos1,
                        criticaPDA1, lecturaAnterior1, misenvios.total_EnvioGPS, TipoEnergia1);//, infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida1);
            }

            if (!nroContador2.trim().equals("")) {
                guardarDatosAEnviarNuevo(nroContador2, idContador2, lecturaTomada2, causadenolectura2,
                        nrocontadordb, lecturaModificada12, lecturaModificada22, digitos2,
                        criticaPDA2, lecturaAnterior2, misenvios.total_EnvioGPS, TipoEnergia1);//, infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida2);
            }

            if (!nroContador3.trim().equals("")) {
                guardarDatosAEnviarNuevo(nroContador3, idContador3, lecturaTomada3, causadenolectura3,
                        nrocontadordb, lecturaModificada13, lecturaModificada23, digitos3,
                        criticaPDA3, lecturaAnterior3, misenvios.total_EnvioGPS, TipoEnergia1);//, infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida3);
            }
            if (!nroContador4.trim().equals("")) {
                guardarDatosAEnviarNuevo(nroContador4, idContador4, lecturaTomada4, causadenolectura4, nrocontadordb, lecturaModificada14,
                        lecturaModificada24, digitos4, criticaPDA4,
                        lecturaAnterior4, misenvios.total_EnvioGPS, TipoEnergia1);//, infoClienteEntrada.gettablaEntradaClientes_Cuenta(),TipoMedida4);
            }
        } catch (Exception ex) {
            Log.e("ERROR", "[MenuDeLiquidacion] guardarEnvioGPRSNuevo(): " + ex);
        } finally {
            encolarLiquidacion();
        }
    }

    /**
     * API v1: encola como JSON las líneas que se acaban de escribir en ENVIOSGPRS.SDA para esta cuenta (con
     * sus conceptos de CO_COBRO) y despierta el envío. Se encola aunque no haya señal: la cola es persistente.
     * En modo SOAP no hace nada (el envío sigue por envioFacturacionHilos).
     */
    private void encolarLiquidacion() {
        if (colectorLiquidacion.vacio()) return;
        if (!ConfigSync.modoRest(this)) {
            colectorLiquidacion.descartar();
            return;
        }
        try {
            List<String> avisos = new ArrayList<>();
            int n = colectorLiquidacion.encolar(ColaEnvioSqlite.de(this),
                    new LectorCoCobro(new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CO_COBRO.SDA")),
                    !"L".equals(variables.tipoDeRuta), avisos);
            for (String a : avisos) utils.Log(logfile, "[MenuDeLiquidacion]encolarLiquidacion(); " + a);
            escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";encolarLiquidacion;" + n + " items");
        } catch (Exception ex) {
            // La línea ya está en ENVIOSGPRS.SDA: se recupera con la carga de planos de respaldo.
            colectorLiquidacion.descartar();
            utils.Log(logfile, "[MenuDeLiquidacion]encolarLiquidacion(); no se encoló la cuenta "
                    + infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + " -> " + ex);
        }
    }

    /** Arranca SincronizacionService si la terminal envía por API v1 o si quedó algo en la cola. */
    private void iniciarSincronizacion() {
        try {
            ConfigSync cfg = new ConfigSync(this);
            if (getParamsWs() && cadenaURLapi != null && !cadenaURLapi.isEmpty()) {
                cfg.configurar(cadenaURLapi, serialPDA, VariablesGlobales.versionApp);
            }
            ColaEnvioSqlite cola = ColaEnvioSqlite.de(this);
            // Fotos y LBL rechazados se reintentan una vez por apertura (pudo ser un ajuste del servidor ya corregido).
            cola.reintentarErrores(ColaEnvio.FOTO);
            cola.reintentarErrores(ColaEnvio.LBL);
            cola.reintentarErrores(ColaEnvio.EVENTO);
            if (cfg.modoRest() || cola.proximoIntento() >= 0) {
                SincronizacionService.solicitar(this);
            }
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion] iniciarSincronizacion -> " + e);
        }
    }

    /** API v1: encola una foto o un LBL ya terminados (el envío lo hace SincronizacionService). */
    private boolean encolarArchivoRest(String tipo, File archivo) {
        return encolarArchivoRest(tipo, archivo, null);
    }

    /** etiqueta: paso de la metodologia de foto (fachada, medidor, factura, libre) o null. */
    private boolean encolarArchivoRest(String tipo, File archivo, String etiqueta) {
        if (!ConfigSync.modoRest(this)) return false;
        try {
            boolean ok = ArchivoParaEnvio.encolar(ColaEnvioSqlite.de(this), tipo, archivo,
                    infoClienteEntrada.gettablaEntradaClientes_anio(), infoClienteEntrada.gettablaEntradaClientes_mes(),
                    Ciclo, Municipio + Seccion + Division, etiqueta);
            if (!ok) utils.Log(logfile, "[MenuDeLiquidacion]encolarArchivoRest(); no encolado " + tipo + " " + archivo);
            SincronizacionService.solicitar(this);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]encolarArchivoRest(); " + tipo + " " + archivo + " -> " + e);
        }
        return true;
    }

    private void guardarDatosAEnviarNuevo(String NroContador, String IdContador, String
            LecturaTomada, String causadenolectura, String Intentos, String LecturaModificada1, String
                                                  LecturaModificada2,
                                          String Digitos, String criticaPDA, String lecturaanterior, int procedimiento, String TipoEnergia)//, String cuenta, String tipomedida)
    {
        try {
            variables.datodebusqueda = "";
            tomarLector();
            if (causadenolectura.trim().length()>2)
                causadenolectura =causadenolectura.substring(1,3);
            Log.e("INFO", "guardarDatosAEnviarNuevo | infoClienteSalida.lector: " + infoClienteSalida.gettablaClienteSalida_LECTOR().trim());
            if (!infoClienteSalida.gettablaClienteSalida_LECTOR().trim().equals("")) {
                if (infoRegistroSalida.gettablaRegistroSalida_HORALECTURA().trim().equals("") || infoRegistroSalida.gettablaRegistroSalida_HORALECTURA().trim().equals("000000")) {
                    Calendar calen = Calendar.getInstance();
                    String hora = calen.get(Calendar.HOUR) + "";
                    String min = calen.get(Calendar.MINUTE) + "";
                    String sec = calen.get(Calendar.SECOND) + "";
                    hora = String.format("%1$2s", hora).replace(" ", "0");
                    min = String.format("%1$2s", min).replace(" ", "0");
                    sec = String.format("%1$2s", sec).replace(" ", "0");
                    infoRegistroSalida.settablaRegistroSalida_horalectura(hora + min + sec);
                    variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";guardarDatosAEnviarNuevo;" + getPhoneDate() + "-" + getPhoneHour();
                    escribeResumenTiempo(variableResumenLiquidacion + " " + "guardarDatosAEnviarNuevo: Posicion Actual|" + VariablesGlobales.registroactual);
                    infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
                }

                misenvios.setEnvioGPS_ciclo(infoClienteEntrada.gettablaEntradaClientes_Ciclo());
                misenvios.setEnvioGPS_mununicipio(infoClienteEntrada.gettablaEntradaClientes_Municipio());
                misenvios.setEnvioGPS_seccion(infoClienteEntrada.gettablaEntradaClientes_sector());
                misenvios.setEnvioGPS_departamento("15");
                misenvios.setEnvioGPS_anno(infoClienteEntrada.gettablaEntradaClientes_anio());
                misenvios.setEnvioGPS_mes(infoClienteEntrada.gettablaEntradaClientes_mes());
                misenvios.setEnvioGPS_cuenta(infoClienteEntrada.gettablaEntradaClientes_Cuenta().substring(0, 7));
                misenvios.setEnvioGPS_NroContador(NroContador);

                if (IdContador.trim().equals("")) {
                    misenvios.setEnvioGPS_idcontador("0");
                } else {
                    misenvios.setEnvioGPS_idcontador(IdContador);// InfoRegistroEntrada.EREGISTCONCECUTIVO;
                }

                misenvios.setEnvioGPS_lecturatomada(LecturaTomada); //InfoRegistroSalida.SREGISTLECTURATOMADA;
                misenvios.setEnvioGPS_causadenolectura(causadenolectura);//InfoRegistroSalida.SREGISTCAUSADENOLECTURA.Trim().PadLeft(2, '0');
                if (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals("")) {
                    misenvios.setEnvioGPS_descanomalia("LECTURA EXITOSA");
                } else {
                    anomaliaDeLectura.setEncontro_AnomaliaDeNoLectura(0);
                    //nuevo para cambiar lacausa 40 por la 18solo para registrarlo

                    String temp40 = infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim();
                    temp40 = String.format("%1$10s", temp40).replace(" ", "0");

//SE HACE EL AJUSTE PARA LAS CUENTAS NO NORMALIZADAS QUE SE RETIENEN CON CONSUMO ALTO MAYOR A 1000KV NOSE FACTURO PERO SE IDENTIFICA
                    if (anomaliaDeLectura.abrir_AnomaliaDeNoLectura(anomaliaDeLectura.getArchivo_AnomaliaDeNoLectura())) {
                        anomaliaDeLectura.Buscarbinariocausanl(infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim());
                        anomaliaDeLectura.Cerrar_AnomaliaDeNoLectura();
                    }

                    if (anomaliaDeLectura.getEncontro_AnomaliaDeNoLectura() > 0) {
                        String temp = anomaliaDeLectura.getanomaliaDeNoLectura_DESCRIPCION().trim();
                        temp = String.format("%1$-50s", temp).substring(0, 30);
                        misenvios.setEnvioGPS_descanomalia(acents(temp));
                    } else
                        misenvios.setEnvioGPS_descanomalia("Causa Sin Descripcion");
                }
                // Combinar sufijo de ubicación + sufijo OCR (máx 30 chars total)
                String sufijUbicacion = obtenerSufijoUbicacion();
                String sufijOcr       = obtenerSufijoOcr();
                String sufijo = sufijUbicacion.isEmpty() ? sufijOcr
                        : sufijOcr.isEmpty()       ? sufijUbicacion
                        : sufijUbicacion + " " + sufijOcr;
                if (cuentaConsumoNoVerificado.equals(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim())) {
                    sufijo = sufijo.isEmpty() ? "VCONS" : sufijo + " VCONS";
                }

                if (!sufijo.isEmpty()) {
                    String descActual = misenvios.getEnvioGPS_DESCANOMALIA().trim();
                    int espacioDesc   = 30 - sufijo.length() - 1;
                    if (espacioDesc > 0 && descActual.length() > espacioDesc)
                        descActual = descActual.substring(0, espacioDesc);
                    String descFinal = espacioDesc > 0
                            ? descActual + " " + sufijo
                            : sufijo;
                    misenvios.setEnvioGPS_descanomalia(
                            String.format("%1$-30s", descFinal).substring(0, 30));
                }

                String temp1 = infoRegistroSalida.gettablaRegistroSalida_COMENTARIO1().trim();
                temp1 = String.format("%1$2s", temp1).replace(" ", "0");

                misenvios.setEnvioGPS_comentario(temp1);

                misenvios.setEnvioGPS_desccomentario(VariablesGlobales.versionApp);
                // MARCALEIDO mide 12: "Ver0.0.1-261013" (15) dejaba la linea de ENVIOGPRS en 583 y se rechazaba
                // (la lectura no quedaba para envio). Sin el prefijo "Ver" cabe completa: "0.0.1-261013".
                misenvios.setEnvioGPS_MARCALEIDO(VariablesGlobales.versionApp); // version completa: MARCALEIDO ahora es de 15

                if (!infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().trim().equals("")) {//Axx: revisar esto!
                    misenvios.setEnvioGPS_fechayhoralectura(
                            infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().substring(6, 8) + "/" +
                                    infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().substring(4, 6) + "/" +
                                    infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().substring(0, 4) + " " +
                                    infoRegistroSalida.gettablaRegistroSalida_HORALECTURA().substring(0, 2) + ":" +
                                    infoRegistroSalida.gettablaRegistroSalida_HORALECTURA().substring(2, 4) + ":" +
                                    infoRegistroSalida.gettablaRegistroSalida_HORALECTURA().substring(4, 6));
                } else {
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(FechaTrabajo.hoy());

                    String dia = calendar.get(Calendar.DAY_OF_MONTH) + "";
                    String anno = calendar.get(Calendar.YEAR) + "";
                    String mes = (calendar.get(Calendar.MONTH) + 1) + "";
                    String hora = calendar.get(Calendar.HOUR) + "";
                    String min = calendar.get(Calendar.MINUTE) + "";
                    String sec = calendar.get(Calendar.SECOND) + "";

                    dia = String.format("%1$2s", dia).replace(" ", "0");
                    anno = String.format("%1$4s", anno).replace(" ", "0");
                    mes = String.format("%1$2s", mes).replace(" ", "0");
                    hora = String.format("%1$2s", hora).replace(" ", "0");
                    min = String.format("%1$2s", min).replace(" ", "0");
                    sec = String.format("%1$2s", sec).replace(" ", "0");

                    misenvios.setEnvioGPS_fechayhoralectura(dia + "/" + mes + "/" + anno + " " + hora + ":" + min + ":" + sec);
                }

                if (infoClienteSalida.gettablaClienteSalida_LECTOR().trim().equals("")) {
                    tomarLector();
                    infoClienteSalida.settablaClienteSalida_LECTOR(String.format("%1$10s", lector));
                    misenvios.setEnvioGPS_CodLector(variables.getGlobaloperario());
                } else {
                    misenvios.setEnvioGPS_CodLector(infoClienteSalida.gettablaClienteSalida_LECTOR());
                }

                misenvios.setEnvioGPS_primermedidor(infoClienteSalida.gettablaClienteSalida_PRIMERMEDIDOR());
                misenvios.setEnvioGPS_HoraImpresion(medidorSalida.gettablaContadorSalida_TIEMPO());//Ma: Toca preguntarle a victor si es el de clienteSalida.HoraImpresion porque eso quemado no deberia
                misenvios.setEnvioGPS_NombreArchivo(rutaCargadaPDA);

                if (VariablesGlobales.coorTempLatitud.trim().equals("")) {
                    VariablesGlobales.coorTempLatitud = "0.0";
                }
                if (VariablesGlobales.coorTempLongitud.trim().equals("")) {
                    VariablesGlobales.coorTempLongitud = "0.0";
                }

                if (VariablesGlobales.coorTempLongitud.length() > 16) {
                    VariablesGlobales.coorTempLongitud = VariablesGlobales.coorTempLongitud.substring(0, 16);
                }
                if (VariablesGlobales.coorTempLatitud.length() > 16) {
                    VariablesGlobales.coorTempLatitud = VariablesGlobales.coorTempLatitud.substring(0, 16);
                }
                Location posicionGuardar = null;
                if (!coordenadaLatitud.equals("") && !coordenadaLongitud.equals("")) {
                    // Reproceso con la coordenada guardada antes (CUENTASGPS): no es una medida frente al predio.
                    misenvios.setEnvioGPS_Latitud(coordenadaLatitud.replace(",", "."));// txtX.Text;
                    misenvios.setEnvioGPS_Longitud(coordenadaLongitud.replace(",", "."));// txtY.Text;
                    calidadGpsLectura = PosicionCalidad.soloFuente(PosicionCalidad.FUENTE_REGISTRO_PREVIO);
                } else if (posicionVigente()) {
                    misenvios.setEnvioGPS_Latitud(VariablesGlobales.coorTempLatitud.replace(",", "."));// txtX.Text;
                    misenvios.setEnvioGPS_Longitud(VariablesGlobales.coorTempLongitud.replace(",", "."));// txtY.Text;
                    calidadGpsLectura = indicadorManual != 0
                            ? PosicionCalidad.soloFuente(PosicionCalidad.FUENTE_CIERRE_RUTA) : posicionCalidad.calidad();
                } else if ((posicionGuardar = posicionCalidad.elegir()) != null) {
                    // Cadena de respaldo: sin posicion de los ultimos 2 minutos, la mejor conocida de hasta 10 minutos
                    // (menor error efectivo = precision + 1,5 m/s x antiguedad). Ninguna cuenta queda sin coordenada
                    // si el equipo tuvo posicion hace poco.
                    misenvios.setEnvioGPS_Latitud(coordenadaTexto(posicionGuardar.getLongitude())); // mismo cruce que coorTemp*
                    misenvios.setEnvioGPS_Longitud(coordenadaTexto(posicionGuardar.getLatitude()));
                    calidadGpsLectura = indicadorManual != 0
                            ? PosicionCalidad.soloFuente(PosicionCalidad.FUENTE_CIERRE_RUTA) : posicionCalidad.calidad();
                } else {
                    // Sin ninguna posicion de los ultimos 10 minutos: va sin coordenadas.
                    misenvios.setEnvioGPS_Latitud("0.0");
                    misenvios.setEnvioGPS_Longitud("0.0");
                    calidadGpsLectura = PosicionCalidad.soloFuente(indicadorManual != 0
                            ? PosicionCalidad.FUENTE_CIERRE_RUTA : PosicionCalidad.FUENTE_SIN_POSICION);
                }
                coordenadaLongitud = "";
                coordenadaLatitud = "";

                misenvios.setEnvioGPS_NroSatelites(numeroDeSatelitesGPS);

                misenvios.setEnvioGPS_Distancia(infoClienteSalida.gettablaClienteSalida_DISTANCIACALCULADA());//[enerca]  misenvios.setEnvioGPS_Distancia(infoClienteSalida.gettablaClienteSalida_DISTANCIACALCULADA());
                misenvios.setEnvioGPS_FechaHoraSatelite(fechayHoraReportadaGPS);
                misenvios.setEnvioGPS_AltitudSatelite("" + parseStringToInteger(altitudReportadaGPS));
                misenvios.setEnvioGPS_Terminal(terminal);

                if (VariablesGlobales.ultimaNovedad.equals("0000")) {
                    misenvios.setEnvioGPS_IndicadorNovedad("N");// "Ind Nov";
                } else {
                    misenvios.setEnvioGPS_IndicadorNovedad("S");// "Ind Nov";
                }

                if (!variables.impresora.substring(0, 2).equals("LE")) {
                    misenvios.setEnvioGPS_Indcodbarras("N"); //"Ind_CodBa";
                } else {
                    misenvios.setEnvioGPS_Indcodbarras("S"); //"Ind_CodBa";
                }

                misenvios.setEnvioGPS_Intentos(infoRegistroSalida.gettablaRegistroSalida_INTENTOS());
                misenvios.setEnvioGPS_criticapda(criticaPDA);// InfoRegistroSalida.SREGISTLEIDO;
                misenvios.setEnvioGPS_ValorFacturado(infoClienteSalida.gettablaClienteSalida_VALORFACTURADO());

                String temp2 = infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim();
                temp2 = String.format("%1$10s", temp2).replace(" ", "0");
                misenvios.setEnvioGPS_ConsumoFacturado("" + parseStringToInteger(temp2));

                misenvios.setEnvioGPS_SubContribucion("" + parseStringToInteger(infoClienteSalida.gettablaClienteSalida_CONTRIBUCIONENERGIA()));

                if (Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores()) == 1 || (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR2()) == 0 && Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR3()) == 0)) {
                    String temp3 = infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim();
                    temp3 = String.format("%1$10s", parseStringToInteger(temp3)).replace(" ", "0");
                    misenvios.setEnvioGPS_Consumo1(temp3);

                    temp3 = infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim();
                    temp3 = String.format("%1$10s", parseStringToInteger(temp3)).replace(" ", "0");
                    misenvios.setEnvioGPS_Consumo2(temp3);

                    temp3 = infoClienteSalida.gettablaClienteSalida_CONSUMO3().trim();
                    temp3 = String.format("%1$10s", parseStringToInteger(temp3)).replace(" ", "0");
                    misenvios.setEnvioGPS_Consumo3(temp3);
                } else {
                    String temp3 = infoClienteSalida.gettablaClienteSalida_VALOR1().trim();
                    temp3 = String.format("%1$10s", parseStringToInteger(temp3)).replace(" ", "0");
                    misenvios.setEnvioGPS_Consumo1(temp3);

                    temp3 = infoClienteSalida.gettablaClienteSalida_VALOR2().trim();
                    temp3 = String.format("%1$10s", parseStringToInteger(temp3)).replace(" ", "0");
                    misenvios.setEnvioGPS_Consumo2(temp3);

                    temp3 = infoClienteSalida.gettablaClienteSalida_VALOR3().trim();
                    temp3 = String.format("%1$10s", parseStringToInteger(temp3)).replace(" ", "0");
                    misenvios.setEnvioGPS_Consumo3(temp3);
                }
                //faltaria un consumo tres que es el de CT contarores testigos
                misenvios.setEnvioGPS_NroConceptos(infoClienteEntrada.gettablaEntradaClientes_nrocobros());

                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().trim().equals(""))
                    misenvios.setEnvioGPS_IndFacturacion("N");
                else
                    misenvios.setEnvioGPS_IndFacturacion(infoClienteSalida.gettablaClienteSalida_INDFACTURACION());

                String temp4 = infoClienteEntrada.gettablaEntradaClientes_Nrofactura().trim();
                temp4 = String.format("%1$15s", temp4).replace(" ", "0");
                misenvios.setEnvioGPS_NroFactura(temp4);

                temp4 = infoClienteSalida.gettablaClienteSalida_FECHAVENCE().trim();
                temp4 = String.format("%1$8s", temp4).replace(" ", "0");

                if (temp4.equals("00000000")) {
                    Calendar calenda = Calendar.getInstance();
                    calenda.setTime(FechaTrabajo.hoy());

                    String dia = calenda.get(Calendar.DAY_OF_MONTH) + "";
                    String anno = calenda.get(Calendar.YEAR) + "";
                    String mes = (calenda.get(Calendar.MONTH) + 1) + "";

                    dia = String.format("%1$2s", dia).replace(" ", "0");
                    anno = String.format("%1$4s", anno).replace(" ", "0");
                    mes = String.format("%1$2s", mes).replace(" ", "0");

                    misenvios.setEnvioGPS_FechaVence(dia + "/" + mes + "/" + anno);

                    misenvios.setEnvioGPS_FechaCorte(dia + "/" + mes + "/" + anno);
                } else {
                    String temp5 = infoClienteSalida.gettablaClienteSalida_FECHAVENCE().trim();
                    temp5 = String.format("%1$8s", temp5).replace(" ", "0");
                    misenvios.setEnvioGPS_FechaVence(temp5);

                    temp5 = infoClienteSalida.gettablaClienteSalida_FECHACORTE().trim();
                    temp5 = String.format("%1$8s", temp5).replace(" ", "0");
                    misenvios.setEnvioGPS_FechaCorte(temp5);
                }

                if (lecturaModificada11.trim().length() > 9)
                    lecturaModificada11 = lecturaModificada11.substring(4, 9);
                misenvios.setEnvioGPS_LecturaModificada1(lecturaModificada11);// InfoRegistroSalida.SREGISTLECTURAMODIFICADA1.Trim().PadLeft(10, '0');
                if (lecturaModificada21.trim().length() > 9)
                    lecturaModificada21 = lecturaModificada21.substring(4, 9);
                misenvios.setEnvioGPS_LecturaModificada2(lecturaModificada21);// InfoRegistroSalida.SREGISTLECTURAMODIFICADA2.Trim().PadLeft(10, '0');

                misenvios.setEnvioGPS_Digitos(Digitos);// InfoRegistroEntrada.EREGISTNROENTEROS.Trim().PadLeft(1, '0');
                misenvios.setEnvioGPS_digitochequeo(infoRegistroSalida.gettablaRegistroSalida_CUENTA().substring(7, 10));
                misenvios.setEnvioGPS_Procesado("N");

                misenvios.setEnvioGPS_NumeroConceptos(infoClienteEntrada.gettablaEntradaClientes_nrocobros());
                misenvios.setEnvioGPS_PrimerConcepto(infoClienteEntrada.gettablaEntradaClientes_primercobro());

                misenvios.setEnvioGPS_CritiaSIEC(ultimaCriticaLectura);//ultimaCriticaLectura
                misenvios.setEnvioGPS_CodNovedad(variables.ultimaNovedad);

                String temp6 = lecturaanterior.replace(",", ".").trim();
                temp6 = String.format("%1$10s", parseStringToInteger(temp6)).replace(" ", "0");
                misenvios.setEnvioGPS_LecturaAnterior(temp6);

                misenvios.setEnvioGPS_EstadoEnvio("N");

                //NUEVOS DATOS PARA ENVIAR AL SERVIDOR
                //NUEVOS DATOS EN LA COLECCION
                misenvios.setEnvioGPS_MARCACONTADOR(infoRegistroSalida.gettablaRegistroSalida_MARCA());
                // Medidor de la cuenta leida antes que esta; persistente (antes se perdia al cerrar la app).
                misenvios.setEnvioGPS_ULTIMOMEDIDORLEIDO(secuencia().ultimoMedidor());

                misenvios.setEnvioGPS_OBSERVACION1(infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().trim());
                misenvios.setEnvioGPS_CLASESERVICIO(infoClienteEntrada.gettablaEntradaClientes_claseagrupacion().trim());

                misenvios.setEnvioGPS_NMEDIDORES(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores());
                misenvios.setEnvioGPS_NREGISTRADORES(infoMedidorEntrada.gettablaMedidorEntrada_Nroregistros());

                misenvios.setEnvioGPS_IDREGISTRO(infoClienteEntrada.gettablaEntradaClientes_Lugarultimopago().trim());
                Log.e("INFO","guardarDatosAEnviarNuevo | nrocontadordb: " + nrocontadordb);
                Log.e("INFO","guardarDatosAEnviarNuevo | InfoENtradanrocontadordb" + infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos());
                misenvios.setEnvioGPS_NROCONTADORDB(TipoEnergia);
                //nuevo campo
                misenvios.setEnvioGPS_ValorFacturadoASEO("" + infoClienteSalida.gettablaClienteSalida_VALORFACTURADOASEO());
                misenvios.setEnvioGPS_DIASFACTURADOS(infoClienteSalida.gettablaClienteSalida_DIASFACTURADOS());
                misenvios.setEnvioGPS_CRNL("\r\n");

                misenvios.archivo_EnvioGPS = variables.directorioactual + "/DATOSDESALIDA/ENVIOSGPRS.SDA";

                File fileeg = new File(misenvios.archivo_EnvioGPS);

                if (!fileeg.exists()) {
                    try {
                        fileeg.createNewFile();
                    } catch (Exception e) {
                        Log.e("ERROR", "[MenuDeLiquidacion]guardarDatosAEnviarNuevo() | no crea gprs " + e.getMessage());
                        utils.Log(logfile, "[MenuDeLiquidacion]guardarDatosAEnviarNuevo(), No se pudo crear:" + fileeg.getAbsolutePath() + " | Error -> " + e.getMessage());
                        e.printStackTrace();
                    }
                }

                //crear el protocolo para este otro recurso
                try {
                    if (misenvios.abrir_EnvioGPS(misenvios.archivo_EnvioGPS)) {
                        misenvios.escribir_EnvioGPS(misenvios.total_EnvioGPS + 1);
                        misenvios.total_EnvioGPS++;
                        colectorLiquidacion.agregar(misenvios, calidadGpsLectura, MetasConsumo.json( // copia ya: misenvios se reutiliza
                                infoClienteSalida.gettablaClienteSalida_CONSUMOAHORRO(),
                                infoClienteSalida.gettablaClienteSalida_CONSUMOEXCEDENTE(),
                                infoClienteSalida.gettablaClienteSalida_VALORCONSUMOADICIONAL(),
                                diasCicloAhorrarPaga),
                                infoRegistroSalida.gettablaRegistroSalida_INFORME()); // solo por JSON: no esta en ENVIOGPRS

                        misenvios.Cerrar_EnvioGPS();
                        //crea la copia de seguridad del archivo de lecturas
                        misenvios.archivo_EnvioGPS = VariablesGlobales.directorioBackUp + "CopiaRespaldoLecturas.sda";

                        File filegps = new File(misenvios.archivo_EnvioGPS);

                        if (!filegps.exists()) {
                            try {
                                filegps.createNewFile();
                            } catch (Exception ep) {
                                if (ValidandoNoEnv == 0) {
                                    mensajeT("No se Pudo crear CopiaRespaldoLecturas\n " + ep.getMessage(), msgCorto);
                                }
                            }
                        }
                        if (misenvios.abrir_EnvioGPS(misenvios.archivo_EnvioGPS)) {
                            misenvios.escribir_EnvioGPS(misenvios.total_EnvioGPS + 1);
                            misenvios.Cerrar_EnvioGPS();
                        }
                        //crear el protocolo para este otro recurso
                    } else {
                        utils.Log(logfile, "[MenuDeLiquidacion]guardarDatosAEnviarNuevo();No se pudo Leer:" + fileeg.getAbsolutePath());

                        if (ValidandoNoEnv == 0) {
                            mensajeT(("No se pudo registrar en el archivo de datos " + misenvios.archivo_EnvioGPS), msgMedio);
                        }
                    }
                } catch (Exception e) {
                    utils.Log(logfile, "[MenuDeLiquidacion]guardarDatosAEnviarNuevo();" + e.getMessage());
                    if (ValidandoNoEnv == 0) {
                        mensajeT(("Problema Abriendo\n Guardando respaldo envios"), msgMedio);
                    }
                }
            }
        } catch (Exception ex) {
            utils.Log(logfile, "[guardarDatosAEnviarNuevo()] Error: " + ex);
        }
    }

    /**
     * Devuelve el código de ubicación a concatenar en descanomalia.
     * Vacío si la lectura fue dentro del rango normal (no requiere trazabilidad).
     * Máximo 6 chars para dejar espacio a la descripción original.
     */
    private String obtenerSufijoUbicacion() {
        // Antes solo se registraba si GENERAL.TXT traia "1" en el campo de distancia (bandera vieja). Ese campo ahora
        // lleva los metros de la ruta, asi que la trazabilidad de ubicacion queda siempre activa.
        if (estadoUbicacion == UBI_SIN_GPS) {
            return "SNGPS";
        } else if (estadoUbicacion == UBI_SIN_COORDENADAS) {
            return "SNCOR";
        } else if (estadoUbicacion == UBI_FUERA_RANGO) {
            if (intentosLecturaFueraRango >= MAX_INTENTOS_FUERA_RANGO) {
                return "SNFUR";
            }
        }
        return "";
    }

    /**
     * Sufijo de trazabilidad OCR para descanomalia.
     * MODLEC → el operario modificó la lectura respecto a lo que detectó el OCR.
     * Vacío si no hubo OCR o si la lectura no fue modificada.
     */
    private String obtenerSufijoOcr() {
        if (lecturaOcrCapturada.isEmpty()) return "";
        String lecturaTomada = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim();
        // Comparar sin ceros a la izquierda
        try {
            long ocr     = Long.parseLong(lecturaOcrCapturada.trim());
            long tomada  = Long.parseLong(lecturaTomada.trim());
            if (ocr != tomada) return "MODLEC";
        } catch (NumberFormatException e) {
            if (!lecturaOcrCapturada.trim().equals(lecturaTomada)) return "MODLEC";
        }
        return "";
    }

    private String acents(String mns) {
        mns = mns.replace("�", ".").replace("á", "a").replace("é", "e").replace("í", "i").replace("ó", "o").replace("ú", "u").replace("ñ", "n").replace("Ñ", "N").replace("Á", "A").replace("É", "E").replace("Í", "I").replace("Ó", "O").replace("Ú", "U").replace("ü", "u").replace("Ü", "U");
        return mns;
    }

    private String nombreRuta() {
        File archivo1 = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/NOMBRE");
        String archivocargado = "";

        if (archivo1.exists()) {
            try {
                RandomAccessFile rFile = new RandomAccessFile(archivo1, "r");
                byte[] byteArray;
                int fileSize = (int) rFile.length();
                byteArray = new byte[fileSize];
                rFile.readFully(byteArray, 0, fileSize);
                archivocargado = new String(byteArray);

                if (archivocargado.length() >= 12)
                    archivocargado = archivocargado.substring(5, 12);//esta en 7 pero debe se 12

                rFile.close();
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return archivocargado;
    }

    private void adicionarNovedad(int tipo, int fuepromediado) {
        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";NOVEDAD ;" + getPhoneDate() + "-" + getPhoneHour();
        escribeResumenTiempo(variableResumenLiquidacion);

        String causalCuentaNueva;
        String causalCuenta;

        String cuentanueva = infoRegistroSalida.gettablaRegistroSalida_CUENTA();

        if (tipo == 1) { //Ax: solo el menu envia 1
            causalCuenta = "77";
            causalCuentaNueva = "Cuenta Nueva...............";
        } else {
            causalCuenta = "88";
            causalCuentaNueva = "Novedad incluida al cliente";
        }

        // SI EL SISTEMA ES UNA NOVEDAD DE ENTREGA TOMAR EL CODIGO DE ESTA
        if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("E"))
            mensajeNovedad = "NOVEDAD ENTREGA";

        VariablesGlobales.ultimaNovedad = "0000";
        String archivo = "NOVEDADES.SDA";
        VariablesGlobales.ultimaNovedad = "0000";
        try {
            Bundle bundle = new Bundle();
            bundle.putString("observacion", causalCuenta + " " + causalCuentaNueva);
            bundle.putString("docnovedad", cuentanueva);
            bundle.putString("codigo", cuentanueva);
            Log.e("error", "nombre " + infoClienteEntrada.gettablaEntradaClientes_Nombre().trim());
            bundle.putString("nombre", infoClienteEntrada.gettablaEntradaClientes_Nombre().trim());//antes .substring(0, 47)
            bundle.putString("dir1", infoClienteEntrada.gettablaEntradaClientes_Direccion());
            bundle.putString("barrio", "CAQUETA");
            bundle.putString("ruta", infoClienteEntrada.gettablaEntradaClientes_Ruta());
            bundle.putString("medidor", infoRegistroSalida.gettablaRegistroSalida_NROCONTADOR());
            bundle.putString("lectura", infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA());
            bundle.putString("lector", lector.trim());
            bundle.putString("ciclo", infoClienteEntrada.gettablaEntradaClientes_Ciclo());
            bundle.putString("periodo", infoClienteEntrada.gettablaEntradaClientes_mes());
            bundle.putString("anno", infoClienteEntrada.gettablaEntradaClientes_anio());
            bundle.putString("path", variables.directorioactual);
            bundle.putString("archivo", archivo);
            bundle.putString("critica", mensajeNovedad);
            bundle.putString("ModeloCiclo", "F");
            bundle.putString("serial", serialPDA);
            bundle.putString("valorfacturado", infoClienteSalida.gettablaClienteSalida_VALORFACTURADO());
            bundle.putString("consumofacturado", infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO());
            bundle.putString("claseservicio", infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio());
            bundle.putInt("fuepromediado", fuepromediado);

            Intent i = new Intent(this, ModuloCaptNovLect.class);
            i.putExtras(bundle);
            startActivityForResult(i, ADICIONARNOVDAD_REQUEST_CODE);
        } catch (Exception e) {
            mensajeT("Error al iniciar actividad de Modulo Capt Nov Lect" + e.getMessage(), msgLargo);
        }
        //Ax: el resto que habia aqui esta en activityforresult
    }

    private void cambiarValoresimpresion() {
        String archivoFormato = VariablesGlobales.directorioactual + "/ValoresFormato.log";
        String valortexto1 = "70";
        String valortexto2 = "0";
        String valortexto3 = "0";
        int DosBarras = 0;
        int ImpresoraRW420 = 0;
        File file = new File(archivoFormato);
        RandomAccessFile archivoLineas;

        try {
            if (!file.exists()) {
                archivoLineas = new RandomAccessFile(file, "rw");
                archivoLineas.seek(archivoLineas.length());
                archivoLineas.writeBytes(valortexto1 + "\r\n");
                archivoLineas.writeBytes(valortexto2 + "\r\n");
                archivoLineas.writeBytes(valortexto3 + "\r\n");
                archivoLineas.writeBytes(DosBarras + "" + "\r\n");
                archivoLineas.writeBytes(ImpresoraRW420 + "" + "\r\n");
                archivoLineas.close();
            }

            // si existe sacar los calores requeridos del archivo guardado
            RandomAccessFile leerArchivo = new RandomAccessFile(file, "rw");

            leerArchivo.seek(0);
            valortexto1 = leerArchivo.readLine().trim();
            valortexto2 = leerArchivo.readLine().trim();
            moverGrafico = parseStringToInteger(valortexto2);
            sinBarSence = parseStringToInteger(leerArchivo.readLine());

            try {
                DosBarras = Integer.parseInt(leerArchivo.readLine());
                ImpresoraRW420 = parseStringToInteger(leerArchivo.readLine());
                EsImpresora521 = ImpresoraRW420;
            } catch (Exception e) {
                if (!file.exists()) {
                    archivoLineas = new RandomAccessFile(file, "rw");
                    archivoLineas.seek(archivoLineas.length());
                    archivoLineas.writeBytes(valortexto1 + "\r\n");
                    archivoLineas.writeBytes(valortexto2 + "\r\n");
                    archivoLineas.writeBytes(valortexto3 + "\r\n");
                    archivoLineas.writeBytes(DosBarras + "" + "\r\n");
                    archivoLineas.writeBytes(ImpresoraRW420 + "" + "\r\n");
                    archivoLineas.close();
                }
                DosBarras = 1;
            }
            leerArchivo.close();
        } catch (NumberFormatException e) {
            e.printStackTrace();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        if (EsImpresora521 == 1) {
            pintarImpresora(R.drawable.impresora_ok521);//.impresora_ok);
            variables.crearArchivoImpresion1(valortexto1, valortexto2, DosBarras);
        } else {
            pintarImpresora(R.drawable.impresora_ok420);//.impresora_ok);
            variables.crearArchivoImpresion420(valortexto1, valortexto2, DosBarras);
        }
    }

    private void ejecutarProcesoDeFoto(String nombre, int guardainforme, int D2Digital, int directorio, String tipoProceso, int veces) {
        llamoatomarfoto = 1;
        apagarLinterna(); // la camara toma el flash

        // Determinar si esta foto corresponde a la lectura del medidor
        // tipoProceso == "" indica foto de medidor; "S" es foto de supervisor/novedad
        esFotoMedidor = ocrHabilitadoEnCuentaActual()
                && (tipoProceso != null && tipoProceso.trim().equals("") && !yaTomoFotoOcr);

        // Foto OCR obligatoria si MODIFICACIONES == "1"
        fotoOcrObligatoria = infoRegistroSalida.gettablaRegistroSalida_MODIFICACIONES().trim().equals("1");

        try {
            vecesImagen = veces;
            int cont = 1;

            variableResumenLiquidacion = nombre + ";ENTRA A TOMAR FOTO ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion);

            if (variables.espc == 0) {
                activaLectorBarras = false;
                String directorioF = "/DCIM/FOTOGRAFIASL/";

                try {
                    String existeFoto;
                    String nombreImagen = "";

                    String dirTrabajo = VariablesGlobales.directorioactual;

                    Calendar calendar = Calendar.getInstance();
                    File foto;

                    try {
                        if (infoClienteEntrada.gettablaEntradaClientes_Clasedeservicio().trim().equals("IC")
                                || infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT")) {
                            existeFoto = dirTrabajo + directorioF + nombre + calendar.get(Calendar.YEAR) + "_4" + tipoProceso + ".jpg";
                            foto = new File(existeFoto.trim());

                            if (foto.exists()) {
                                nombreImagen = nombre + calendar.get(Calendar.YEAR) + "_5" + tipoProceso;
                            } else
                                nombreImagen = nombre + calendar.get(Calendar.YEAR) + "_4" + tipoProceso;
                        } else {
                            //nombre = cuenta + mes
                            existeFoto = dirTrabajo + directorioF + nombre + calendar.get(Calendar.YEAR) + "_" + cont + tipoProceso;
                            foto = new File(existeFoto.trim() + ".jpg");

                            if (foto.exists()) {
                                Log.e("INFO", "EXISTE: " + existeFoto.trim() + ".jpg");
                                while (foto.exists()) {
                                    cont++;

                                    existeFoto = dirTrabajo + directorioF + nombre + calendar.get(Calendar.YEAR) + "_" + cont + tipoProceso;
                                    foto = new File(existeFoto.trim() + ".jpg");

                                    if (!foto.exists()) {
                                        Log.e("INFO", "GUARDA NOMBRE FOTO: " + existeFoto.trim() + ".jpg");
                                        nombreImagen = nombre + calendar.get(Calendar.YEAR) + "_" + cont + tipoProceso;
                                    }
                                }
                            } else {
                                Log.e("INFO", "NO EXISTE: " + existeFoto.trim() + ".jpg");
                                nombreImagen = nombre + calendar.get(Calendar.YEAR) + "_" + cont + tipoProceso;
                            }
                        }

                        nameForIntent = nombreImagen + ".jpg";
                        nombreImagen = dirTrabajo + directorioF + nombreImagen + ".jpg";

                        VariablesGlobales.activarcamarafotografica = 1;

                        String dirEjecutable = VariablesGlobales.directorioactual;

                        int salir = 0;
                        File nombreDeArchivo = new File(dirEjecutable + "/ImagenACapturar.txt");

                        if (nombreDeArchivo.exists())
                            nombreDeArchivo.delete();

                        if (!nombreDeArchivo.exists()) {
                            RandomAccessFile writer2 = new RandomAccessFile(nombreDeArchivo, "rw");
                            writer2.writeBytes(nombreImagen.trim() + ".jpg");
                            writer2.close();
                        }

                        nombredelaImagen = nombreImagen.trim(); //Ax: variable global para guardar nombre de imagen para el metodo II
                        nombredelaImagen_2 = nombredelaImagen;
                        namePhoto = nombredelaImagen;
                        capRegistroActual = VariablesGlobales.registroactual;//Ax: variable global que captura registro actual

                        ejecutarProcesoDeFotoII(veces);//va a tomar foto mientras el codigo continua
                    } catch (Exception e) {
                        mensajeT("PROBLEMA EN ESCRIBIR \nLA FOTOGRAFIA... " + e, msgMedio);
                    }
                } catch (Exception e) {
                    mensajeT("ERROR.. Proceso Modulo de Fotografias para TPL", msgMedio);
                }

                VariablesGlobales.activarcamarafotografica = 0;
                activaLectorBarras = true;
            }
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]ejecutarProcesoDeFoto() Error: " + e.getMessage());
        }
    }

    //Ax este metodo se ejecuta la primera en 'ejecutarProcesoDeFoto' y de nuevo cuando la camara se cierra (LLamado desde onActivityResult )
    //veces es la cantidad de reintentos de tomar foto
    Integer ContadorFoto = 0;

    private void ejecutarProcesoDeFotoII(int veces) {
        try {
            if (veces > 0) {
                Log.e("INFO", "nombredelaImagen: " + nombredelaImagen);
                Uri output = Uri.fromFile(new File(nombredelaImagen));
                File x = new File(nombredelaImagen);
                vecesImagen--;

                if (esFotoMedidor) {
                    // ── MODO OCR: lanzar Activity intermedia de lectura ──────────
                    // Lector IA en vivo (modelo ONNX propio); si el modelo no carga, el mismo abre CamaraLecturaActivity.
                    Log.e("INFO", "esFotoMedidor=true | lanzando LecturaEnVivoActivity");
                    Intent intentOcr = new Intent(this, com.gselectroCaqueta.lectoria.LecturaEnVivoActivity.class);
                    intentOcr.putExtra(CamaraLecturaActivity.EXTRA_NOMBRE_IMAGEN, nombredelaImagen.trim());
                    try {
                        intentOcr.putExtra(com.gselectroCaqueta.lectoria.LecturaEnVivoActivity.EXTRA_TITULO,
                                "Cuenta " + infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim());
                        intentOcr.putExtra(com.gselectroCaqueta.lectoria.LecturaEnVivoActivity.EXTRA_LECTURA_ANTERIOR,
                                infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim());
                    } catch (Exception exDatos) {
                        Log.e("INFO", "LecturaEnVivo: sin cuenta/lectura anterior para el encabezado " + exDatos.getMessage());
                    }
                    camaraAbierta = true;
                    startActivityForResult(intentOcr, CAMARA_LECTURA_REQUEST_CODE);
                    // nombrefoto se actualizará en onActivityResult cuando vuelva
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    // ── MODO NORMAL (foto causal/informe/supervisor) ─────────────
                    Log.e("INFO", "ingresasusp|SDK MAYOR |entra a foto: " + nameForIntent);
                    nwdispatchTakePictureIntent();
                    nombrefoto = VariablesGlobales.directorioactual + "/DCIM/FOTOGRAFIASL/" + x.getName();
                    Log.e("INFO", "ingresasusp|nombreFoto " + nombrefoto);
                } else {
                    Log.e("INFO", "ingresasusp|SDK MENOR | entra a foto: " + nombredelaImagen);

                    Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    int code = TAKE_PICTURE;
                    intent.putExtra(MediaStore.EXTRA_OUTPUT, output);
                    startActivityForResult(intent, code);
                    nombrefoto = output.getPath();
                }
            } else {
                vecesImagen = 0;
                if (exitoImagen > 0) { //la foto si existe (aparentemente)
                    try {
                        metodo = "ProcesaFotosAsync";
                        TaskHelper.execute(new AsyncCallWS(), metodo);
                    } catch (Exception ex) {
                        utils.Log(logfile, "ejecutarProcesoDeFotoII() " + ex.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            utils.Log(logfile, "ERROR: Proceso Modulo de Fotografias II" + e.getMessage());
            mensajeT("ERROR: Proceso Modulo de Fotografias II", msgMedio);
        }
    }

    /**
     * esto cambio...................actualizar
     * Ax es llamado desde ejecutarProcesoDeFotoII cuando la foto haya sido tomada correctamente, entonces pasa a tomar
     * una segunda foto. "foto2" se activa para ir al metodo II y se desactiva en el III, lo inverso pasa con "foto2_1".
     * "foto2_1" controla para donde se dirige en OnactivityResult
     */
//
//
//
////                foto2 = false;
////                foto2a = false;
//
//
//
//                        //Ax: en este punto se procede a hacer envio de la foto, se crea el archivo F y se procede a enviar
//
//                            //escribe algo como: 102236_89999_20180301_115323_06.jpg    ;X
////                            else {
////                                 EnviarFotos();
////                            }
//
////                foto2 = false;
////                foto2a = false;
////            foto2 = false;
////            foto2a = false;
    public String ejecutarProcesoDeFotoIII() {
        String return_msg = " ✓ | ";
        String nombretempfoto = "";

        try {
            if (nombrefoto.trim().isEmpty()) {
                return " | | ";
            } else {
                nombretempfoto = new File(nombrefoto).getName();
                nombretempfoto = nombretempfoto.substring(0, nombretempfoto.indexOf("_")); //Ax: sacar cuenta del nombre de la foto
            }
            Utils utils2 = new Utils();
            String mensajefoto = utils2.ReduceImagen2(nombrefoto, getPhoneDate() + "-" + getPhoneHour() + " C: " + txtLatitud.getText().toString() + " : " + txtLongitud.getText().toString());
            File nombrefotoFile = new File(nombrefoto);

            if (!mensajefoto.trim().equals("")) {
                // Solo se borra si quedo vacia: una foto que no se pudo reducir sigue siendo la evidencia.
                if (nombrefotoFile.exists() && nombrefotoFile.length() == 0) nombrefotoFile.delete();
                utils.Log(logfile, mensajefoto + ", cuenta " + nombretempfoto + ", Registro:" + capRegistroActual + ", Foto:" + nombrefoto);
                return_msg = " |" + nombretempfoto + "| ";
            } else {
                //Ax: en este punto se procede a hacer envio de la foto, se crea el archivo F y se procede a enviar
                File foto = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/" + "F" + Ciclo + Municipio + Seccion + Division);

                if (!nombrefoto.trim().isEmpty()) {
                    if (nombrefotoFile.length() > 100000) {
                        utils2.ReduceImagen2(nombrefoto, "");//Ax: intento de bajarle a algunas fotos que se escapan al proceso de reduccion
                    }
                    if (!utils.EscribirLinea(foto, String.format("%1$-50s", nombrefoto.substring(nombrefoto.lastIndexOf("/") + 1, nombrefoto.length())) + ";X\r\n")) { //Aqui llena el archivo de fotos con el nombre de la foto tomada//'X'es no enviada
                        utils.Log(logfile, "[MenuDeLiquidacion]procesarimagen(). Problema Grabando Nombre de Foto" + mensajefoto);
                        return_msg = " |" + nombretempfoto + "|Problema Grabando Nombre de Foto";
                    } else {
                        if (!encolarArchivoRest(ColaEnvio.FOTO, nombrefotoFile, etiquetasFoto.remove(nombrefotoFile.getName()))) EnviarFotos();
                    }
//

                    utils.CrearCopia(nombrefotoFile.getAbsolutePath(), VariablesGlobales.directorioBackUp + nombrefotoFile.getName());
                } else {
                    return_msg = " |" + nombretempfoto + "| ";
                }
            }
        } catch (Exception ex) {
            utils.Log(logfile, "ejecutarProcesoDeFoto3 " + ex.getMessage());
            return_msg = " |" + nombretempfoto + "| " + ex.getMessage();
        }
        return return_msg;
    }

    // - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - NUEVA FORMA PARA TOMAR LA FOTO
    private void nwdispatchTakePictureIntent() {
        imageUri = createImageUri(nameForIntent);

        if (imageUri != null) {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
            CodigoIntent = TAKE_PICTURE;
            camaraAbierta = true;
            activityResultLauncher.launch(takePictureIntent);
        } else {
            Toast.makeText(this, "No se pudo crear el archivo para la imagen", Toast.LENGTH_SHORT).show();
            alVolverDeCamara(false);
        }
    }

    /**
     * Copia la foto que dejo la camara (entrada de MediaStore) al archivo de la app y borra la entrada del
     * telefono para que no quede repetida en la galeria publica. Si la copia falla, la entrada se deja.
     */
    private boolean traerFotoDeLaCamara(Uri origen, String destino) {
        if (origen == null || destino == null || destino.trim().isEmpty()) return false;
        File archivo = new File(destino);
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists()) carpeta.mkdirs();
        try (java.io.InputStream in = getContentResolver().openInputStream(origen);
             FileOutputStream out = new FileOutputStream(archivo)) {
            if (in == null) throw new IOException("la camara no devolvio la foto");
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.getFD().sync();
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]traerFotoDeLaCamara() " + destino + ": " + ex.getMessage());
            return false;
        }
        try {
            getContentResolver().delete(origen, null, null);
        } catch (Exception ignorado) {
        }
        return archivo.length() > 0;
    }

    private Uri createImageUri(String fileName) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, "DCIM/FOTOGRAFIASL");

        ContentResolver resolver = getContentResolver();
        return resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
    }

    ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    int resultado = result.getResultCode();
                    Intent data = result.getData();
                    try {
                        if (CodigoIntent == TAKE_PICTURE) {//Respuesta Tomar fotos en liq.
                            if (resultado == RESULT_OK) {
                                vecesImagen = 0;
                                exitoImagen = 1;
                                boolean conContenido = fotoConContenido(imageUri);
                                // La camara guarda en /DCIM/FOTOGRAFIASL del telefono (MediaStore no deja otra
                                // carpeta principal) y nombrefoto apunta a OKINNOMFES/DCIM/FOTOGRAFIASL: se trae
                                // antes de procesarla; si no, ReduceImagen2 no la encuentra y la foto no se envia.
                                if (conContenido) traerFotoDeLaCamara(imageUri, nombrefoto);
                                ejecutarProcesoDeFotoII(vecesImagen);//Ax: idealmente se tomo la foto
                                alVolverDeCamara(conContenido);
                            } else {//Ax: No se tomo foto
                                Log.e("error", "resul foto nook " + vecesImagen);
                                fotoConContenido(imageUri); // borra la entrada vacia que dejo la camara
                                alVolverDeCamara(false);
                                vecesImagen = 0;
                            }
                        }
                    } catch (Exception ex) {
                        Log.e("ERROR", "[MenuDeLiquidacion]onActivityResultLauncher|ERROR|" + ex.getMessage());
                        utils.Log(logfile, "[MenuDeLiquidacion]onActivityResultLauncher()| Error -> " + ex.getMessage());
                    }
                }
            });

    //----------------------------------------------------------------------------------------------------------------PROCESO DEENVIODEFOTOS NUEVO
    //revisa el archivo F, por los no enviados y envia de a 50
    public void EnviarFotos() {
        if (ConfigSync.modoRest(this)) { // API v1: las fotos van por la cola (encolarArchivoRest)
            SincronizacionService.solicitar(this);
            return;
        }
        try {
            String respuesta;
            int cantFotos = 20;

            RutaZip = VariablesGlobales.directorioactual + "/DATOSDEENTRADA/" + "FOTOS" + Municipio + Seccion + Division + ".ZIP";
            List<String> fotos = new ArrayList<String>(); //Ax: Contendra lista de solo  archivos JPG
            int desde = 51;
            int hasta = 52;

            String g = VariablesGlobales.directorioactual + "/DATOSDEENTRADA/" + "F" + Ciclo + Municipio + Seccion + Division;
            if (!new File(g).exists()) {
                return;
            }

            FileReader r = new FileReader(g); //Ax: se recorre el archivo para capturar las no eviadas o en envio
            BufferedReader reader = new BufferedReader(r);
            String linea;
            int conteo = 0;
            int conteoPos = 0;
            posicfotocont = new int[cantFotos + 1];//Ax: va a guardar la posicion real de la linea
            String Ultimafoto = "";
            while ((linea = reader.readLine()) != null) {
                conteo++;
                if (linea.substring(desde, hasta).equals("X") || linea.substring(desde, hasta).equals("_")) {
                    File fotop = new File(VariablesGlobales.directorioactual + "/DCIM/FOTOGRAFIASL/" + linea.substring(0, 50).trim());
                    // Manda a reprocesar las imagenes si hay alguna que se haya escapado a la reduccion anterior
                    if (fotop.length() > 100000) {
                        utils.ReduceImagen2(nombrefoto, getPhoneDate() + "-" + getPhoneHour() + " C: " + txtLatitud.getText().toString() + " : " + txtLongitud.getText().toString());
                        continue;
                    }

                    if (fotop.exists()) {
                        conteoPos++;
                        if (conteoPos == 20) {
                            break;
                        }

                        fotos.add(VariablesGlobales.directorioactual + "/DCIM/FOTOGRAFIASL/" + linea.substring(0, 50).trim());
                        posicfotocont[conteoPos] = conteo;
                    }
                }
            }
            r.close();

            if (fotos.size() > 0) {
                ArrayList filestoZip = new ArrayList(); //Contiene los archivos por comprimir

                for (String x : fotos) { //Recorrer cada jpg encontrado para añadirlo
                    filestoZip.add(new File(x));
                }
                respuesta = utils.CreaZip(RutaZip, filestoZip);

                Log.e("error", "envio fotos :" + respuesta);
                if (!respuesta.contains("✓")) {
                    mensajeT("Error Comprimiendo \n Archivos por enviar", msgLargo);
                    return;
                }

                Log.e("error", procesandoenvioenHilos_CPCAN + " envio fotos1 " + comprobarconexiones(true));
                if (!comprobarconexiones(true)) return;

                if (procesandoenvioenHilos_chat) {
                    contadorChat = 0;
                    taskChat.cancel(true);
                }

                procesandoenvioenHilos_CPCAN = 1;
                try {
                    metodo = "EnviarFotosServer";
                    TaskHelper.execute(new AsyncCallWS(), metodo);
                    banderaWsOcupado = true;
                } catch (Exception ex) {
                    mensajeT(ex.getMessage(), msgLargo);
                    banderaWsOcupado = false;//Bandera conexion ocupada
                    utils.Log(logfile, "[Comunicaciones] EnviarFotosServer(): " + ex.getMessage());
                    procesandoenvioenHilos_CPCAN = 0;
                }
            } else {
                mensajeT("No hay fotografia(s) para enviar", msgLargo);
            }
        } catch (Exception ex) {
            mensajeT("Error en el envio de fotos \n " + ex.getMessage(), msgLargo);
            Log.e("INFO","[MenuDeLiquidacion] EnviarFotosServer()- Error en el envio de fotos \n " + ex.getMessage());
            utils.Log(logfile, "[MenuDeLiquidacion] EnviarFotosServer()-: " + ex.getMessage());
        }
    }

    public void actualizaFotos() { //Recorre el archivo de fotos para actualizar los que si se fueron "Y"
        try {
            int desde = 51;
            int hasta = 52;
            String path = VariablesGlobales.directorioactual + "/DATOSDEENTRADA/F" + Ciclo + Municipio + Seccion + Division;
            FileReader r = new FileReader(path); //Ax: se recorre el archivo para actualizar las eviadas
            File fileName = new File(path + "_temp");
            BufferedReader reader = new BufferedReader(r);
            String linea;
            int conteo = 0;

            while ((linea = reader.readLine()) != null) {
                conteo++;

                for (int i = 0; i < posicfotocont.length; i++) {
                    if (conteo == posicfotocont[i]) {
                        linea = linea.substring(0, desde) + "Y" + linea.substring(hasta);
                        continue;
                    }
                }
                utils.EscribirLinea(fileName, linea + "\r\n");
            }
            r.close();

            File fpath = new File(path);
            try {
                if (reader != null) reader.close();

                fpath.delete();
            } catch (Exception ex) {
                mensajeT("Error en la actualizacion de fotos.. \n " + ex.getMessage(), msgLargo);
                utils.Log(logfile, "[Comunicaciones] actualizaFotos()..: " + ex.getMessage());
            }
            fileName.renameTo(fpath);
        } catch (Exception ex) {
            mensajeT("Error en la actualizacion de fotos \n " + ex.getMessage(), msgLargo);
            utils.Log(logfile, "[Comunicaciones] actualizaFotos().: " + ex.getMessage());
        }
    }

    /***
     * Ax: Trata de armar el zip, comprobar carpetas del server, enviar zip, y descomprimir remoto, luego borra el zip del cel.
     *
     * @return
     */
    public String EnviarFotosServerAsync() {
        File file = new File(RutaZip);

        try {
            WSSoap wsoap = new WSSoap(URL, paginaWs);
            String ArchivoAEnviarRecibir = rutaAdministrador.trim() + "CIC" + Ciclo + "\\C" + Municipio + Seccion + Division + "\\"; //D:ENRUTADOR_X/CIC0809/C1851011/
            String hash = utils.Md5Hash(RutaZip);
            Log.e("error", ArchivoAEnviarRecibir + " directorio fotos " + file.getName());
            String nombremetodo = "VerificarSiexiste_Directorio_Archivo";//No usar la variable "metodo" pues es global
            String respuesta = wsoap.VerificarSiexisteDirectorioArchivo(nombremetodo, ArchivoAEnviarRecibir, file.getName());//Ax: Se comprueba si existe la ruta destino remota

            if (!respuesta.equals("true")) {
                utils.Log(logfile, "[MenuDeLiquidacion]EnviarFotosServerAsync(): " + "Envio de Fotos, No se ha encontrado destino en el servidor!");
                return "Envio de Fotos, \n No se ha encontrado destino en el servidor!";
            }

            nombremetodo = "Terminal_ToServerReceive";
            respuesta = wsoap.TerminalToServerReceive(nombremetodo, ArchivoAEnviarRecibir, parseStringToInteger(esComprimido), RutaZip, trama);//Enviar Datos al servidor

            if (!(respuesta.equals("4") || respuesta.equals("1"))) {
                utils.Log(logfile, "[MenuDeLiquidacion]EnviarFotosServerAsync(): " + "Envio de Fotos,No se pudo Enviar Archivo al servidor");
                return "Envio de Fotos, \n No se pudo Enviar Archivo al servidor";
            }

            metodo = "Descomprime";
            respuesta = wsoap.Descomprimir(metodo, ArchivoAEnviarRecibir + "\\FOTOGRAFIAS", ArchivoAEnviarRecibir + file.getName(), hash, serialPDA);

            if (!respuesta.equals("true")) {
                utils.Log(logfile, "[MenuDeLiquidacion]EnviarFotosServerAsync(): " + "Envio de Fotos, No se pudo descomprimir remoto");
                return "Envio de Fotos, \n No se pudo descomprimir remoto";
            }

            actualizaFotos();
            file.delete();
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]EnviarFotosServerAsync(): " + ex.getMessage());
            return "Error al enviar fotos al servidor\n, intente de nuevo";
        } finally {
            banderaWsOcupado = false;//Bandera conexion ocupada
            procesandoenvioenHilos_CPCAN = 0;
        }
        metodo = "EnviarFotosServer";
        return "Proceso de Fotos Exitoso! ✓";
    }
    //----------------------------------------------------------------------------------------------------------------

    private void ejecutarSumatoriaConsumoACobrar() {
        if (infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim().equals(""))
            infoClienteSalida.settablaClienteSalida_consumo2("0");
        if (infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim().equals(""))
            infoClienteSalida.settablaClienteSalida_consumo1("0");
        if (infoClienteSalida.gettablaClienteSalida_CONSUMO3().trim().equals(""))
            infoClienteSalida.settablaClienteSalida_consumo3("0");

        if (infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim().length() == 0)
            infoRegistroEntrada.settablaRegistroDeEntrada_Factormultipicacion("1");

        //donde meter esto para que el sistema detecte a los consumos altos normalizados detecte y no deje imprimir y adicionalmente  muestre aviso de entregar carta
        if ((infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("003")
                || infoClienteSalida.gettablaClienteSalida_IMPRESORA().trim().equals("CONS. ALTO DV3"))) {
            //aqui cabe laidea de que so es menor a 1000kw no seguarde elindicador 40¡¡?
            if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("A")) {
                activaCritica = true;
                infoRegistroSalida.settablaRegistroSalida_causadenolectura("18");
                //mirar si lo dejas aqui o lo retiramos
                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Escribio 18 aqui  5;" + getPhoneDate() + "-" + getPhoneHour();

                escribeResumenTiempo(variableResumenLiquidacion + " " + "Escbribio consumo alto desviacion aqui 5|" + VariablesGlobales.registroactual);

                infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
            }
        }

        //finalizar nueva metodologia

        if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R")) {
            Log.e("error2", "valor consumo 1 " + variables.consumoactual + "-" + infoClienteSalida.gettablaClienteSalida_CONSUMO1());
            infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger("" + (variables.ejecutarAjusteUnidades(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1()) + (variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion()))))));
            infoRegistroSalida.settablaRegistroSalida_consumotomado(infoClienteSalida.gettablaClienteSalida_CONSUMO1());
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ejecutarSumatoriaConsumoACobrar;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + " " + "ejecutarSumatoriaConsumoACobrar: Posicion Actual|" + VariablesGlobales.registroactual);
            infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
        } else {
            LeyoActiva = 1;
            infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger((variables.ejecutarAjusteUnidades(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2()) +
                    (variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion())))) + ""));

            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ejecutarSumatoriaConsumoACobrar else;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + " " + "ejecutarSumatoriaConsumoACobrar else: Posicion Actual|" + VariablesGlobales.registroactual);
            infoRegistroSalida.settablaRegistroSalida_consumotomado("" + Math.round(variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion())));
            infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);

            if (parseStringToDouble(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores()) > 1) {
                //mirar las otras opciones de donde tomar los valores a cobrar
                if (String.format("%1$1s", infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()).replace(" ", "0").equals("1")) {
                    variables.consumoactual = parseStringToDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte());
                }

                if (parseStringToDouble(infoClienteSalida.gettablaClienteSalida_VALOR1()) == 0 || (parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1()) == 0
                        && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2()) == 0
                        && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3()) == 0
                        && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4()) == 0
                        && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5()) == 0)) {
                    infoClienteSalida.settablaClienteSalida_valor1(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_VALOR1()) + (variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion())) + "");
                } else {
                    if (parseStringToDouble(infoClienteSalida.gettablaClienteSalida_VALOR2()) == 0 || parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores()) == 2) {
                        if ((parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1()) == 0
                                && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2()) == 0
                                && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3()) == 0
                                && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4()) == 0
                                && parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5()) == 0))
                            infoClienteSalida.settablaClienteSalida_valor1("" + parseStringToDouble(infoClienteSalida.gettablaClienteSalida_VALOR1()) + (variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion())));
                        else
                            infoClienteSalida.settablaClienteSalida_valor2("" + (variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion())));
                    } else
                        infoClienteSalida.settablaClienteSalida_valor3("" + (variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion())));
                }
            }
        }

        Log.e("error2", "data a validar " + infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim() + "-" + infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim() + "-" + infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R")
                + LeyoActiva);

        if ((parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) > 0 && parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) > 0) ||
                (parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) > 0 && !infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R")) ||
                (LeyoActiva == 1 && parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) > 0)) {
            Log.e("error2", "entra en consumo3 1" + infoClienteSalida.gettablaClienteSalida_CONSUMO1() + "--" + infoClienteSalida.gettablaClienteSalida_CONSUMO2());

            if (parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1()) < parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2()) / 2) {
                infoClienteSalida.setTablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()))));
            } else {
                Log.e("error2", "entra en consumo3 2");
                infoClienteSalida.setTablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + variables.ejecutarAjusteUnidades(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1()) - ((parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2()) / 2)) + parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2()))));
                Log.e("error2", "entra en consumo3 2.1");

                if (parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO3()) == 0) {
                    infoClienteSalida.settablaClienteSalida_consumo3("" + parseStringToInteger((variables.ejecutarAjusteUnidades(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1()) - ((parseStringToDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2()) / 2)))) + ""));
                }
            }
        } else {
            int ConsumoAcumulado=0;
            if (!infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal().trim().equals(""))
            {
                ConsumoAcumulado = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_consumoreal().trim());
            }
            int CalcularConsumoAFactura = (parseStringToInteger(infoClienteSalida.getTablaClienteSalida_CONSUMOFACTURADO().trim()) + ConsumoAcumulado);
            CalcularConsumoAFactura += variables.consumoactual * parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim());
            infoClienteSalida.setTablaClienteSalida_CONSUMOFACTURADO("" + CalcularConsumoAFactura);
        }

        //---------------------------------------------------------------------------------------------------
    }

    private void evaluarDistancia() {
        // SECLAUSURA Y SE PONE LA FUNCION POR MEDIDOR ANTES DE LIQUIDAR EL ARCHIVO
        if (indicadorManual == 0) {
            if (encenderEstadoActualGPS == 1) {
                if (txtLatitud.getText().toString().trim().equals("0.00") || txtLatitud.getText().toString().trim().equals("0") || txtLatitud.getText().toString().trim().equals("")) {
                    capturarCoordenadasPredio();
                }
                if (txtLongitud.getText().toString().trim().equals("0.00") || txtLongitud.getText().toString().trim().equals("0") || txtLongitud.getText().toString().trim().equals("")) {
                    capturarCoordenadasPredio();
                }
                ultimaLongitud = txtLongitud.getText().toString();
                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Finaliza gps;" + getPhoneDate();
                escribeResumenTiempo(variableResumenLiquidacion);

                reportarDistancia();// proceso para enviar el reporte a la base de datos

                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";Finaliza Distancia;" + getPhoneDate();
                escribeResumenTiempo(variableResumenLiquidacion);
            }
        }
    }

    //------------------------------------------------------------------------------------------------------------------------------------------------------------
    /**
     * Verifica al cargar cada cliente si la foto OCR es obligatoria (MODIFICACIONES==1).
     * Si es obligatoria y aún no se tomó:
     *  - Muestra alerta al técnico
     *  - Bloquea campo de lectura, anomalía y menú
     *  - Deja habilitado solo el botón de tomar foto
     * Si ya se tomó o no es obligatoria, restaura la UI normal.
     */
    private void verificarFotoObligatoriaAlCargarCliente() {
        fotoOcrObligatoria = false;//"1";//infoClienteEntrada.getTablaEntradaClientes_NN4().trim().equals("1");
        Log.e("INFO","[MenuDeLiquidacion]verificarFotoObligatoriaAlCargarCliente() modificaa: " + infoRegistroSalida.gettablaRegistroSalida_MODIFICACIONES().trim());
        Log.e("INFO","[MenuDeLiquidacion]verificarFotoObligatoriaAlCargarCliente() Cliente: " + infoRegistroSalida.gettablaRegistroSalida_CUENTA().trim());
        Log.e("INFO","[MenuDeLiquidacion]verificarFotoObligatoriaAlCargarCliente() fotoOcrObligatoria: " + fotoOcrObligatoria);
        Log.e("INFO","[MenuDeLiquidacion]verificarFotoObligatoriaAlCargarCliente() yaTomoFotoOcr: " + yaTomoFotoOcr);
        if (fotoOcrObligatoria && !yaTomoFotoOcr) {
            androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(this);
            builder.setTitle("Foto obligatoria");
            builder.setMessage("Esta cuenta requiere la lectura por fotografía. Con «Tomar foto» se abre la cámara.");
            builder.setCancelable(false);
            builder.setPositiveButton("Tomar foto", (dialog, which) -> capturaImagenFotografica());
            builder.setNegativeButton("Ahora no", null);
            builder.show();
        }
    }

    // ======================================================================== foto obligatoria (EBSA)
    //
    // EBSA no factura sin registro fotografico. Cuando el sistema exige la foto, queda pendiente
    // (FotoObligatoria, en disco) y no se cambia de cliente por ningun camino hasta tomarla o hasta que
    // un supervisor lo autorice con su codigo y clave de LECTOR.TXT. La autorizacion queda en
    // RESUMENTIEMPO.SDA y viaja al servidor como evento foto_desbloqueo.

    private FotoObligatoria fotoObligatoria;
    /** La camara se abrio y no ha vuelto: lo que intente avanzar en ese lapso es el flujo de la lectura. */
    private boolean camaraAbierta = false;
    private androidx.appcompat.app.AlertDialog dialogoFotoPendiente;
    private int intentosClaveSupervisor = 0;
    /** Ultima posicion recibida (cualquier proveedor), para ubicar los eventos. */
    private Location ultimaPosicionEvento;
    private Linterna linterna;
    private ImageButton btnLinterna;

    private FotoObligatoria fotoObligatoria() {
        if (fotoObligatoria == null) fotoObligatoria = FotoObligatoria.de(this);
        return fotoObligatoria;
    }

    // Muestra de control de la factura impresa (MuestraFactura): misma compuerta, otro almacen. extra = "tipo|esperado".
    private FotoObligatoria muestraFactura;
    /** Digitos del codigo de barras del cupon de la ultima factura impresa, y su cuenta. */
    private String barrasImpresas = "", cuentaBarrasImpresas = "";
    /** El lector de barras se abrio para la muestra (no para el rural). */
    private boolean validandoMuestra = false;
    private int intentosBarrasMuestra = 0;
    private String ultimoCodigoMuestra = "";
    private static final int INTENTOS_BARRAS_MUESTRA = 3;

    private FotoObligatoria muestraFactura() {
        if (muestraFactura == null) muestraFactura = FotoObligatoria.de(this, "muestra_factura");
        return muestraFactura;
    }

    // Bloque D: foto de la factura recien impresa que pide la metodologia (otro almacen; extra = "causal|25").
    private FotoObligatoria facturaMetodo;

    private FotoObligatoria facturaMetodo() {
        if (facturaMetodo == null) facturaMetodo = FotoObligatoria.de(this, "foto_factura_metodo");
        return facturaMetodo;
    }

    /** La exigencia que bloquea ahora: la foto de la lectura, la factura de la metodologia y la muestra. null = nada. */
    private FotoObligatoria exigenciaActiva() {
        if (fotoObligatoria().hayPendiente()) return fotoObligatoria();
        if (facturaMetodo().hayPendiente()) return facturaMetodo();
        if (muestraFactura().hayPendiente()) return muestraFactura();
        return null;
    }

    private static String tipoMuestra(FotoObligatoria.Pendiente p) {
        int i = p.extra.indexOf('|');
        return i < 0 ? p.extra : p.extra.substring(0, i);
    }

    private static String esperadoMuestra(FotoObligatoria.Pendiente p) {
        int i = p.extra.indexOf('|');
        return i < 0 ? "" : p.extra.substring(i + 1);
    }

    /** Cumple la exigencia; si queda otra, el avance pasa a ella y se pide; si no, se ejecuta. */
    private void liberarExigencia(FotoObligatoria g) {
        int avance = g.cumplir();
        FotoObligatoria siguiente = exigenciaActiva();
        if (siguiente != null) {
            siguiente.diferirAvance(avance);
            new Handler(android.os.Looper.getMainLooper()).post(this::mostrarDialogoFotoPendiente);
        } else {
            ejecutarAvanceDiferido(avance);
        }
    }

    /**
     * Tras imprimir la factura de la cuenta en pantalla: si cae en la muestra (~5 %), queda exigida la foto de la
     * factura o la lectura de su codigo de barras. Una cuenta ya validada en el periodo no se vuelve a pedir.
     */
    private void exigirMuestraFactura() {
        try {
            if (indicadorManual != 0) return;
            String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
            if (!cuenta.equals(cuentaBarrasImpresas)) return; // esta cuenta no imprimio factura con plantilla
            String anno = infoClienteEntrada.gettablaEntradaClientes_anio().trim();
            String mes = infoClienteEntrada.gettablaEntradaClientes_mes().trim();
            String tipo = MuestraFactura.tipo(infoClienteEntrada.gettablaEntradaClientes_Ruta(), anno, mes, cuenta);
            if (tipo == null) return;
            if (MuestraFactura.BARRAS.equals(tipo) && barrasImpresas.isEmpty()) tipo = MuestraFactura.FOTO; // plantilla sin cupon
            AlmacenEstado hechas = AlmacenEstado.de(this, "muestra_factura_hechas");
            String clave = anno + mes + "." + cuenta;
            String hecha = hechas.leer(clave);
            if (hecha != null && !hecha.trim().isEmpty()) return;
            hechas.guardar(clave, tipo);
            muestraFactura().exigir(cuenta, codCuentaActual(), anno, mes, cuenta + "_" + mes, VariablesGlobales.registroactual,
                    "muestra " + tipo, System.currentTimeMillis(), tipo + "|" + barrasImpresas);
            intentosBarrasMuestra = 0;
            ultimoCodigoMuestra = "";
            escribeResumenTiempo(cuenta + ";MUESTRA FACTURA;" + getPhoneDate() + "-" + getPhoneHour() + ";tipo=" + tipo);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]exigirMuestraFactura() " + e.getMessage());
        }
    }

    private void registrarValidacionFactura(FotoObligatoria.Pendiente p, boolean ok, String dato, String supervisor) {
        java.util.Map<String, Object> datos = new java.util.LinkedHashMap<>();
        datos.put("tipo", tipoMuestra(p));
        datos.put("ok", ok);
        datos.put("dato", dato);
        datos.put("esperado", esperadoMuestra(p));
        datos.put("intentos", intentosBarrasMuestra);
        if (supervisor != null) {
            datos.put("supervisor_codigo", supervisor);
            datos.put("metodo", codigoAutorizacion.isEmpty() ? "clave" : "codigo");
            if (!codigoAutorizacion.isEmpty()) datos.put("codigo", codigoAutorizacion);
            codigoAutorizacion = "";
        }
        registrarEvento(EventoMovil.VALIDACION_FACTURA, p.codCuenta, p.anno, p.mes, datos);
    }

    /** Resultado del lector de barras abierto por la muestra. */
    private void verificarBarrasMuestra(String leido) {
        FotoObligatoria.Pendiente p = muestraFactura().pendiente();
        if (p == null || !MuestraFactura.BARRAS.equals(tipoMuestra(p))) return;
        ultimoCodigoMuestra = MuestraFactura.soloDigitos(leido);
        intentosBarrasMuestra++;
        if (MuestraFactura.coincide(leido, esperadoMuestra(p))) {
            escribeResumenTiempo(p.cuenta + ";MUESTRA FACTURA BARRAS OK;" + getPhoneDate() + "-" + getPhoneHour() + ";intentos=" + intentosBarrasMuestra);
            registrarValidacionFactura(p, true, ultimoCodigoMuestra, null);
            mensajeT("Codigo de la factura verificado", msgCorto);
            liberarExigencia(muestraFactura());
            return;
        }
        escribeResumenTiempo(p.cuenta + ";MUESTRA FACTURA BARRAS NO COINCIDE;" + getPhoneDate() + "-" + getPhoneHour()
                + ";leido=" + ultimoCodigoMuestra + ";intento=" + intentosBarrasMuestra);
        mensajeT(intentosBarrasMuestra < INTENTOS_BARRAS_MUESTRA
                ? "El codigo no corresponde a la factura de la cuenta " + p.cuenta + ". Escanee el cupon de esa factura."
                : "El codigo no coincide despues de " + INTENTOS_BARRAS_MUESTRA + " intentos: se requiere la clave del supervisor.", msgLargo);
        mostrarDialogoFotoPendiente();
    }

    /**
     * cod_cuenta del servidor (regis_lecturas), igual al que arma el envio de la lectura. La cuenta del
     * cliente ya viene completa (ENVIOGPRS la parte en 7 + digito de 3; aqui no hay que volver a pegarle
     * el digito, eso duplicaba los ultimos 3). Sin ceros a la izquierda, como ColectorLiquidacion.
     */
    private String codCuentaActual() {
        String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        int i = 0;
        while (i < cuenta.length() - 1 && cuenta.charAt(i) == '0') i++;
        return cuenta.substring(i);
    }

    /** Deja pendiente la foto que el sistema exige para la cuenta en pantalla. */
    private void exigirFotoCuentaActual(String motivo) {
        exigirFotoCuentaActual(motivo, "");
    }

    /** extra: "" (una foto) o el plan de la metodologia "M|causal|25|paso". */
    private void exigirFotoCuentaActual(String motivo, String extra) {
        if (indicadorManual != 0) return; // liquidacion automatica: no hay tecnico frente a la camara
        String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        String mes = infoClienteEntrada.gettablaEntradaClientes_mes().trim();
        fotoObligatoria().exigir(cuenta, codCuentaActual(), infoClienteEntrada.gettablaEntradaClientes_anio().trim(), mes,
                cuenta + "_" + mes, VariablesGlobales.registroactual, motivo, System.currentTimeMillis(), extra);
        escribeResumenTiempo(cuenta + ";FOTO OBLIGATORIA;" + getPhoneDate() + "-" + getPhoneHour() + ";" + motivo);
    }

    // ======================================================================== metodologias de foto (bloque D)
    //
    // La oficina define por causal (si obliga fotografia) y por critica que fotos se toman: guiada (fachada y medidor
    // antes de imprimir, factura despues) o libres (1 a 3). Sin metodologia se pide una foto, como siempre.
    // El paso en curso va en el extra de la foto pendiente ("M|causal|25|1"), asi sobrevive a un cierre de la app.

    /** Nombre del archivo de la foto -> paso de la metodologia, para mandarlo con la foto. */
    private final java.util.Map<String, String> etiquetasFoto = new java.util.concurrent.ConcurrentHashMap<>();

    private static final String PLAN = "M|";

    private File dirEntrada() {
        return new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA");
    }

    // ------------------------------------------------------------------ busqueda por codigo de barras (bloque F)

    /** El lector se abrio para buscar la cuenta (boton de barras o menu), no para la muestra ni la rural. */
    private boolean buscandoPorBarras = false;

    /** Boton de barras de la barra superior y menu lateral: lee un codigo y salta a esa cuenta de la ruta. */
    private void iniciarBusquedaPorBarras() {
        if (bloqueadoPorFotoPendiente()) return;
        code.setLength(0);
        txtElectura.setText("");
        verificaBarras = false;
        buscandoPorBarras = true;
        startBarCodeReader(true, "");
    }

    /**
     * Solo el codigo de barras de la factura (cupon GS1-128: la cuenta va en la referencia 8020) -> esa cuenta.
     * Otro codigo (p. ej. el del medidor) no se busca. Usa el indice de "Buscar Cliente" (en segundo plano).
     */
    private void buscarPorCodigoBarras(String leido) {
        final String texto = leido.trim();
        final String cuentaCupon = com.gselectroCaqueta.impresion.CodigoBarras.cuentaDesdeCupon(texto);
        if (cuentaCupon == null) {
            escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";BUSQUEDA BARRAS NO ES FACTURA;"
                    + getPhoneDate() + "-" + getPhoneHour() + ";leido=" + texto.replace(';', ' '));
            mensajeT("Ese codigo no es el de una factura. Lea el codigo de barras del cupon de pago.", msgMedio);
            return;
        }
        final String dir = dirEntrada().getAbsolutePath();
        escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";BUSQUEDA BARRAS;"
                + getPhoneDate() + "-" + getPhoneHour() + ";leido=" + texto.replace(';', ' ')
                + (cuentaCupon != null ? ";cuenta=" + cuentaCupon : ""));
        new Thread(() -> {
            int[] r = null;
            String error = null;
            try {
                r = ubicarCodigoBarras(com.gselectroCaqueta.tablas.IndiceBusquedaClientes.obtener(dir), cuentaCupon, texto);
            } catch (Exception e) {
                error = e.getMessage();
            }
            final int[] res = r;
            final String err = error;
            runOnUiThread(() -> irAResultadoBarras(res, cuentaCupon, texto, err));
        }, "BusquedaBarras").start();
    }

    /** {6, cliente} de la cuenta del cupon; null si no esta en la ruta. */
    static int[] ubicarCodigoBarras(com.gselectroCaqueta.tablas.IndiceBusquedaClientes ix, String cuentaCupon, String texto) {
        if (cuentaCupon == null) return null;
        int n = ix.total();
        for (int i = 0; i < n; i++)
            if (sinCerosIzq(ix.getCuenta(i)).equals(cuentaCupon)) return new int[]{6, ix.getCliente(i)};
        return null;
    }

    private static String sinCerosIzq(String s) {
        String x = s == null ? "" : s.trim();
        int i = 0;
        while (i < x.length() - 1 && x.charAt(i) == '0') i++;
        return x.substring(i);
    }

    private void irAResultadoBarras(int[] res, String cuentaCupon, String texto, String error) {
        try {
            if (error != null) {
                utils.Log(logfile, "[MenuDeLiquidacion]buscarPorCodigoBarras() " + error);
                mensajeT("No se pudo buscar en la ruta: " + error, msgMedio);
                return;
            }
            if (res == null) {
                mensajeT(cuentaCupon != null ? "La cuenta " + cuentaCupon + " no esta en esta ruta"
                        : "No esta en esta ruta: " + texto, msgMedio);
                return;
            }
            if (bloqueadoPorFotoPendiente()) return; // pudo quedar una foto pendiente mientras se leia
            secuencia().iniciarBusqueda(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim(), variables.clienteactual,
                    System.currentTimeMillis());
            VariablesGlobales.tipodebusqueda = res[0];
            VariablesGlobales.datodebusqueda = String.valueOf(res[1]);
            buscarCuentaMedidor(VariablesGlobales.datodebusqueda, 0);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]irAResultadoBarras() " + e.getMessage());
            mensajeT("Problema en la busqueda por codigo de barras", msgMedio);
        }
    }

    /** La causal del tecnico (no la 18 automatica) tiene "Obliga fotografia" = No y la ruta no obliga fotos. */
    private boolean causalSinFoto() {
        try {
            String causal = infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim();
            if (causal.isEmpty() || causal18Automatica()) return false;
            if (variables.obligafotos.trim().equals("1")) return false;
            if (infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("X")) return false;
            return Boolean.FALSE.equals(MetodoFoto.causalObligaFoto(dirEntrada(), causal));
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]causalSinFoto() " + e.getMessage());
            return false;
        }
    }

    /** Metodologia de la causal del tecnico o, si no hay, de la critica (LEIDO). null = una foto. */
    private MetodoFoto metodoFotoCuentaActual() {
        try {
            String causal = infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim();
            if (!causal.isEmpty() && !causal18Automatica()) return MetodoFoto.buscar(dirEntrada(), MetodoFoto.CAUSAL, causal);
            String leido = infoRegistroSalida.gettablaRegistroSalida_LEIDO().trim();
            return leido.isEmpty() ? null : MetodoFoto.buscar(dirEntrada(), MetodoFoto.CRITICA, leido);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]metodoFotoCuentaActual() " + e.getMessage());
            return null;
        }
    }

    /** Arranca la metodologia: deja anotada la factura (si la pide) y exige el primer paso con su instruccion. */
    private void iniciarMetodoFoto(MetodoFoto m) {
        if (indicadorManual != 0) return;
        String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        AlmacenEstado plan = AlmacenEstado.de(this, "foto_factura_plan");
        if (m.pasoFactura() != null) {
            plan.guardar("cuenta", cuenta);
            plan.guardar("plan", m.clave());
        } else {
            plan.borrar("cuenta", "plan");
        }
        escribeResumenTiempo(cuenta + ";METODOLOGIA FOTO;" + getPhoneDate() + "-" + getPhoneHour() + ";" + m.clave() + ";" + m.metodo);
        if (m.pasosAntes().isEmpty()) return; // solo la factura: se pide al imprimir
        exigirFotoCuentaActual("metodologia " + m.clave(), PLAN + m.clave() + "|0");
        new Handler(android.os.Looper.getMainLooper()).post(this::mostrarDialogoFotoPendiente);
    }

    /** Tras imprimir: si la metodologia de esta cuenta pide la factura, queda exigida su foto. */
    private void exigirFacturaMetodo() {
        try {
            if (indicadorManual != 0) return;
            AlmacenEstado plan = AlmacenEstado.de(this, "foto_factura_plan");
            String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
            String c = plan.leer("cuenta");
            if (c == null || !c.trim().equals(cuenta)) return;
            String clave = plan.leer("plan");
            plan.borrar("cuenta", "plan");
            String mes = infoClienteEntrada.gettablaEntradaClientes_mes().trim();
            facturaMetodo().exigir(cuenta, codCuentaActual(), infoClienteEntrada.gettablaEntradaClientes_anio().trim(), mes,
                    cuenta + "_" + mes, VariablesGlobales.registroactual, "factura impresa", System.currentTimeMillis(), clave == null ? "" : clave);
            escribeResumenTiempo(cuenta + ";FOTO FACTURA METODOLOGIA;" + getPhoneDate() + "-" + getPhoneHour() + ";" + clave);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]exigirFacturaMetodo() " + e.getMessage());
        }
    }

    /** Paso en curso de una exigencia con metodologia. */
    private static final class PasoEnCurso {
        final MetodoFoto metodo;
        final int indice;
        final MetodoFoto.Paso paso;

        PasoEnCurso(MetodoFoto metodo, int indice, MetodoFoto.Paso paso) {
            this.metodo = metodo;
            this.indice = indice;
            this.paso = paso;
        }
    }

    /** null = exigencia sin metodologia (foto de siempre o muestra). */
    private PasoEnCurso pasoEnCurso(FotoObligatoria g, FotoObligatoria.Pendiente p) {
        try {
            if (g == facturaMetodo()) {
                MetodoFoto m = MetodoFoto.desdeClave(dirEntrada(), p.extra);
                MetodoFoto.Paso paso = m != null ? m.pasoFactura() : null;
                return paso != null ? new PasoEnCurso(m, 0, paso) : null;
            }
            if (g != fotoObligatoria() || !p.extra.startsWith(PLAN)) return null;
            String[] c = p.extra.split("\\|", -1); // M|tipo|codigo|indice
            if (c.length < 4) return null;
            MetodoFoto m = MetodoFoto.buscar(dirEntrada(), c[1], c[2]);
            if (m == null) return null;
            int i = Math.max(0, Integer.parseInt(c[3].trim()));
            if (m.esLibre()) return i < m.libres ? new PasoEnCurso(m, i, m.pasosAntes().get(0)) : null;
            return i < m.pasosAntes().size() ? new PasoEnCurso(m, i, m.pasosAntes().get(i)) : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** Despues de una foto valida: si la metodologia tiene otro paso, queda pendiente ese. true = sigue pendiente. */
    private boolean avanzarPasoMetodo(FotoObligatoria.Pendiente p) {
        PasoEnCurso e = pasoEnCurso(fotoObligatoria(), p);
        if (e == null) return false;
        int sig = e.indice + 1;
        int total = e.metodo.esLibre() ? e.metodo.libres : e.metodo.pasosAntes().size();
        if (sig >= total) return false;
        fotoObligatoria().exigir(p.cuenta, p.codCuenta, p.anno, p.mes, p.nombre, p.registro, p.motivo, System.currentTimeMillis(),
                PLAN + e.metodo.clave() + "|" + sig);
        return true;
    }

    /**
     * Navegacion con foto pendiente. -1 = no hay pendiente (navegar normal). Si la hay, el paso pedido se guarda y se
     * hace al cumplir la foto (con la camara abierta quien avanza es el flujo de la lectura: impresion y paso al
     * siguiente siguen en segundo plano). Si la pantalla no esta en la cuenta de la foto (la app se abrio de nuevo),
     * la navegacion lleva a esa cuenta y devuelve 1; si ya esta en ella devuelve 0 (no se movio).
     */
    private int navegacionConFotoPendiente(int direccion) {
        FotoObligatoria g = exigenciaActiva();
        if (g == null) return -1;
        FotoObligatoria.Pendiente p = g.pendiente();
        g.diferirAvance(direccion);
        int resultado = 0;
        if (p.registro > 0 && VariablesGlobales.registroactual != p.registro) {
            VariablesGlobales.registroactual = p.registro;
            leerInformacionUsuario(1);
            if (indicadorManual == 0) txtElectura.setEnabled(true);
            resultado = 1;
        }
        if (!camaraAbierta) {
            escribeResumenTiempo(p.cuenta + ";FOTO PENDIENTE;" + getPhoneDate() + "-" + getPhoneHour() + ";intento de cambiar de cliente");
            new Handler(android.os.Looper.getMainLooper()).post(this::mostrarDialogoFotoPendiente);
        }
        return resultado;
    }

    /** Para las opciones del menu que llevan a otro cliente o sacan de la liquidacion. */
    private boolean bloqueadoPorFotoPendiente() {
        if (exigenciaActiva() == null) return false;
        mostrarDialogoFotoPendiente();
        return true;
    }

    /** Vuelve la camara. valida = la foto tiene contenido. */
    private void alVolverDeCamara(boolean valida) {
        camaraAbierta = false;
        if (nameForIntent != null && nameForIntent.endsWith(NovedadMedidor.SUFIJO_FOTO + ".jpg") && novedadPendiente() != null) {
            alVolverFotoNovedad(valida);
            return;
        }
        FotoObligatoria g = exigenciaActiva();
        if (g == null) return;
        FotoObligatoria.Pendiente p = g.pendiente();
        if (g == muestraFactura()) {
            // Solo la foto de la factura (nombre ..._nF.jpg) cumple la muestra; la del medidor no.
            boolean esFactura = nameForIntent != null && nameForIntent.endsWith(MuestraFactura.SUFIJO_FOTO + ".jpg");
            if (valida && esFactura && MuestraFactura.FOTO.equals(tipoMuestra(p))) {
                escribeResumenTiempo(p.cuenta + ";MUESTRA FACTURA FOTO TOMADA;" + getPhoneDate() + "-" + getPhoneHour());
                registrarValidacionFactura(p, true, nameForIntent, null);
                liberarExigencia(g);
            } else {
                mostrarDialogoFotoPendiente();
            }
            return;
        }
        if (valida) {
            PasoEnCurso paso = pasoEnCurso(g, p);
            escribeResumenTiempo(p.cuenta + ";FOTO OBLIGATORIA TOMADA;" + getPhoneDate() + "-" + getPhoneHour()
                    + (paso != null ? ";paso=" + paso.paso.etiqueta : ""));
            if (g == fotoObligatoria() && avanzarPasoMetodo(p)) {
                mostrarDialogoFotoPendiente(); // siguiente paso (o "otra foto" en las libres)
                return;
            }
            liberarExigencia(g);
        } else {
            escribeResumenTiempo(p.cuenta + ";FOTO OBLIGATORIA NO TOMADA;" + getPhoneDate() + "-" + getPhoneHour());
            mostrarDialogoFotoPendiente();
        }
    }

    /** true si la foto que devolvio la camara (MediaStore) tiene bytes; si quedo vacia se borra la entrada. */
    private boolean fotoConContenido(Uri uri) {
        if (uri == null) return false;
        long tam;
        try (android.content.res.AssetFileDescriptor fd = getContentResolver().openAssetFileDescriptor(uri, "r")) {
            if (fd == null) return false;
            tam = fd.getLength(); // UNKNOWN_LENGTH (-1) si el proveedor no lo sabe: el archivo existe, se acepta
        } catch (Exception e) {
            return false; // no se puede abrir: no hay foto
        }
        if (tam == 0) {
            try {
                getContentResolver().delete(uri, null, null);
            } catch (Exception ignorado) {
            }
            return false;
        }
        return true;
    }

    private void ejecutarAvanceDiferido(final int avance) {
        if (avance == FotoObligatoria.AVANCE_NINGUNO) return;
        runOnUiThread(() -> {
            try {
                abrirArchivosDeFacturacion();
                if (avance == FotoObligatoria.AVANCE_ADELANTE) {
                    if (avanzarRegistro() == 0) retrocedeRegistro();
                } else {
                    if (retrocedeRegistro() == 0) avanzarRegistro();
                }
                variables.numdigitos = 0;
                if (indicadorManual == 0) {
                    if (VariablesGlobales.totalprediosleidos == infoClienteEntrada.getTotal_TablaEntradaClientes()) {
                        mensajeT("AAA. Proceso de Lecturas concluido ", msgLargo);
                        visualizarInformacionCliente(3);
                    } else {
                        visualizarInformacionCliente(0);
                    }
                }
            } catch (Exception e) {
                utils.Log(logfile, "[MenuDeLiquidacion]ejecutarAvanceDiferido() " + e.getMessage());
            } finally {
                cerrarArchivosSiNoHayPendiente();
            }
        });
    }

    /** Al volver a la liquidacion (o al abrirla despues de un cierre) con una foto pendiente: a esa cuenta y a pedirla. */
    private void reanudarFotoPendiente() {
        if (!camaraAbierta && novedadPendiente() != null) {
            dialogoFotoNovedad(novedadPendiente());
            return;
        }
        if (camaraAbierta || exigenciaActiva() == null) return;
        mostrarDialogoFotoPendiente();
    }

    private void mostrarDialogoFotoPendiente() {
        if (isFinishing()) return;
        FotoObligatoria g = exigenciaActiva();
        if (g == null) return;
        final FotoObligatoria.Pendiente p = g.pendiente();
        if (dialogoFotoPendiente != null && dialogoFotoPendiente.isShowing()) return;
        androidx.appcompat.app.AlertDialog.Builder b = DialogosLectura.builder(this);
        LinearLayout cuerpo = DialogosLectura.cuerpo(this);
        if (g == muestraFactura()) {
            boolean barras = MuestraFactura.BARRAS.equals(tipoMuestra(p));
            b.setTitle("Control de la factura impresa");
            DialogosLectura.texto(cuerpo, "La cuenta " + p.cuenta + " salió en la muestra de control.");
            DialogosLectura.texto(cuerpo, barras ? "Escanee el código de barras del cupón de la factura que acaba de imprimir."
                    : "Tome una foto de la factura que acaba de imprimir, completa y legible.");
            DialogosLectura.aviso(cuerpo, "No puede pasar a otro cliente sin hacerlo.");
            DialogosLectura.nota(cuerpo, "Si no es posible, el supervisor autoriza con su código y clave.");
            b.setView(DialogosLectura.desplazable(cuerpo));
            b.setCancelable(false);
            b.setPositiveButton(barras ? "Escanear código" : "Tomar foto", (d, w) -> relanzarFotoPendiente());
            b.setNeutralButton("Clave del supervisor", (d, w) -> pedirClaveSupervisor());
            dialogoFotoPendiente = b.create();
            dialogoFotoPendiente.show();
            return;
        }
        final PasoEnCurso enCurso = pasoEnCurso(g, p);
        if (enCurso != null && enCurso.metodo.esLibre() && enCurso.indice > 0) {
            // Fotos libres: ya tomo al menos una; puede tomar otra o terminar.
            b.setTitle("¿Otra foto?");
            DialogosLectura.contexto(cuerpo, "Cuenta " + p.cuenta, "Lleva " + enCurso.indice + " de " + enCurso.metodo.libres + " fotos");
            DialogosLectura.texto(cuerpo, enCurso.paso.instruccion);
            b.setView(DialogosLectura.desplazable(cuerpo));
            b.setCancelable(false);
            b.setPositiveButton("Tomar otra", (d, w) -> relanzarFotoPendiente());
            b.setNegativeButton("Terminar", (d, w) -> {
                escribeResumenTiempo(p.cuenta + ";FOTOS LIBRES TERMINADAS;" + getPhoneDate() + "-" + getPhoneHour() + ";fotos=" + enCurso.indice);
                liberarExigencia(fotoObligatoria());
            });
            dialogoFotoPendiente = b.create();
            dialogoFotoPendiente.show();
            return;
        }
        if (enCurso != null) {
            int total = g == fotoObligatoria() && !enCurso.metodo.esLibre() ? enCurso.metodo.pasosAntes().size() : 1;
            b.setTitle(total > 1 ? "Foto " + (enCurso.indice + 1) + " de " + total + ": " + enCurso.paso.titulo
                    : "Foto: " + enCurso.paso.titulo);
            DialogosLectura.aviso(cuerpo, "No puede pasar a otro cliente sin tomarla.");
            DialogosLectura.contexto(cuerpo, "Cuenta " + p.cuenta, null);
            DialogosLectura.texto(cuerpo, enCurso.paso.instruccion);
        } else {
            b.setTitle("Foto obligatoria");
            DialogosLectura.aviso(cuerpo, "No puede pasar a otro cliente sin tomarla.");
            DialogosLectura.texto(cuerpo, "La cuenta " + p.cuenta + " requiere registro fotográfico"
                    + (p.motivo.isEmpty() ? "" : " (" + p.motivo + ")") + ".");
        }
        DialogosLectura.nota(cuerpo, "Si la cámara no funciona, avise al supervisor: debe autorizar con su código y clave.");
        b.setView(DialogosLectura.desplazable(cuerpo));
        b.setCancelable(false);
        b.setPositiveButton("Tomar foto", (d, w) -> relanzarFotoPendiente());
        b.setNeutralButton("Clave del supervisor", (d, w) -> pedirClaveSupervisor());
        dialogoFotoPendiente = b.create();
        dialogoFotoPendiente.show();
    }

    private void relanzarFotoPendiente() {
        FotoObligatoria g = exigenciaActiva();
        if (g == null) return;
        FotoObligatoria.Pendiente p = g.pendiente();
        try {
            abrirArchivosDeFacturacion();
            if (!infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim().equals(p.cuenta) && p.registro > 0) {
                // La app se cerro con la foto pendiente o el registro cambio: se vuelve a la cuenta de la foto.
                VariablesGlobales.registroactual = p.registro;
                leerInformacionUsuario(1);
                visualizarInformacionCliente(0);
            }
            if (g == muestraFactura()) {
                if (MuestraFactura.BARRAS.equals(tipoMuestra(p))) {
                    validandoMuestra = true;
                    startBarCodeReader(false, "");
                } else {
                    ejecutarProcesoDeFoto(p.nombre, 1, tipoFotoDigital, 1, MuestraFactura.SUFIJO_FOTO, 1);
                }
                return;
            }
            cod_cuentaUlt_foto = p.cuenta;
            mesUlt_foto = p.mes;
            yaTomoFotoOcr = true; // foto de registro, no la de OCR
            PasoEnCurso enCurso = pasoEnCurso(g, p);
            ejecutarProcesoDeFoto(p.nombre, 1, tipoFotoDigital, 1, "", 1);
            if (enCurso != null && nameForIntent != null) etiquetasFoto.put(nameForIntent, enCurso.paso.etiqueta);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]relanzarFotoPendiente() " + e.getMessage());
            mostrarDialogoFotoPendiente();
        } finally {
            cerrarArchivosSiNoHayPendiente();
        }
    }

    private void pedirClaveSupervisor() {
        final FotoObligatoria g = exigenciaActiva();
        if (g == null) return;
        final FotoObligatoria.Pendiente p = g.pendiente();

        LinearLayout caja = DialogosLectura.cuerpo(this);
        DialogosLectura.texto(caja, "Cuenta " + p.cuenta + (g == muestraFactura() ? " sin control de la factura." : " sin foto.")
                + " La autorización queda registrada con su código.");
        // Selector solo visual: muestra un juego de campos a la vez. Al autorizar se usa el que este lleno, como siempre
        // (si hay codigo de un solo uso, ese; si no, codigo y clave).
        final View[] gruposClave = new View[2];
        final View[] grupoUnico = new View[1];
        DialogosLectura.segmentado(caja, "Código y clave", "Código de un solo uso", opcion -> {
            if (gruposClave[0] == null) return;
            gruposClave[0].setVisibility(opcion == 0 ? View.VISIBLE : View.GONE);
            gruposClave[1].setVisibility(opcion == 0 ? View.VISIBLE : View.GONE);
            grupoUnico[0].setVisibility(opcion == 1 ? View.VISIBLE : View.GONE);
        });
        final EditText txtCodigo = DialogosLectura.campo(caja, "Código del supervisor", false, null,
                android.text.InputType.TYPE_CLASS_NUMBER, 0);
        final EditText txtClave = DialogosLectura.campo(caja, "Clave", false, null,
                android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD, 0);
        final EditText txtCodigoUnico = DialogosLectura.campo(caja, "Código de 6 dígitos que le dio el supervisor", false, "6 dígitos",
                android.text.InputType.TYPE_CLASS_NUMBER, 6);
        gruposClave[0] = DialogosLectura.grupo(txtCodigo);
        gruposClave[1] = DialogosLectura.grupo(txtClave);
        grupoUnico[0] = DialogosLectura.grupo(txtCodigoUnico);
        grupoUnico[0].setVisibility(View.GONE);

        final androidx.appcompat.app.AlertDialog dlg = DialogosLectura.builder(this)
                .setTitle("Autorización del supervisor")
                .setView(DialogosLectura.desplazable(caja))
                .setCancelable(false)
                .setPositiveButton("Autorizar", null)
                .setNegativeButton("Volver", (d, w) -> mostrarDialogoFotoPendiente())
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String unico = txtCodigoUnico.getText().toString().trim();
            if (!unico.isEmpty()) {
                validarCodigoUnico(g, p, unico, dlg, txtCodigoUnico);
                return;
            }
            String codigo = txtCodigo.getText().toString().trim();
            ClaveSupervisor.Supervisor s = ClaveSupervisor.validar(
                    new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/LECTOR.TXT"), codigo, txtClave.getText().toString());
            if (s == null) {
                intentosClaveSupervisor++;
                escribeResumenTiempo(p.cuenta + ";CLAVE SUPERVISOR INCORRECTA;" + getPhoneDate() + "-" + getPhoneHour()
                        + ";codigo=" + codigo + ";intento=" + intentosClaveSupervisor);
                txtClave.setText("");
                DialogosLectura.mostrarError(txtClave, "Código o clave de supervisor incorrectos.");
                return;
            }
            dlg.dismiss();
            if (g == muestraFactura()) {
                autorizarSinMuestra(p, s);
            } else {
                autorizarSinFoto(p, s);
            }
        }));
        dlg.show();
    }

    private void autorizarSinFoto(FotoObligatoria.Pendiente p, ClaveSupervisor.Supervisor s) {
        long ahora = System.currentTimeMillis();
        long segundos = p.desdeMs > 0 ? Math.max(0, (ahora - p.desdeMs) / 1000) : 0;
        escribeResumenTiempo(p.cuenta + ";FOTO DESBLOQUEADA POR SUPERVISOR;" + getPhoneDate() + "-" + getPhoneHour()
                + ";supervisor=" + s.codigo + " " + s.nombre + ";motivo=" + p.motivo + ";pendiente_seg=" + segundos
                + ";intentos_fallidos=" + intentosClaveSupervisor);

        java.util.Map<String, Object> datos = new java.util.LinkedHashMap<>();
        datos.put("supervisor_codigo", s.codigo);
        datos.put("supervisor_nombre", s.nombre);
        datos.put("motivo", p.motivo);
        datos.put("foto", p.nombre);
        datos.put("pendiente_segundos", segundos);
        datos.put("intentos_fallidos", intentosClaveSupervisor);
        datos.put("metodo", codigoAutorizacion.isEmpty() ? "clave" : "codigo");
        if (!codigoAutorizacion.isEmpty()) datos.put("codigo", codigoAutorizacion);
        codigoAutorizacion = "";
        registrarEvento(EventoMovil.FOTO_DESBLOQUEO, p.codCuenta, p.anno, p.mes, datos);

        intentosClaveSupervisor = 0;
        mensajeT("Autorizado por " + s.nombre + ". Quedo registrado.", msgLargo);
        FotoObligatoria activa = exigenciaActiva();
        liberarExigencia(activa != null && activa != muestraFactura() ? activa : fotoObligatoria());
    }

    private void autorizarSinMuestra(FotoObligatoria.Pendiente p, ClaveSupervisor.Supervisor s) {
        escribeResumenTiempo(p.cuenta + ";MUESTRA FACTURA AUTORIZADA POR SUPERVISOR;" + getPhoneDate() + "-" + getPhoneHour()
                + ";supervisor=" + s.codigo + " " + s.nombre + ";tipo=" + tipoMuestra(p) + ";leido=" + ultimoCodigoMuestra
                + ";intentos=" + intentosBarrasMuestra);
        registrarValidacionFactura(p, false, ultimoCodigoMuestra, s.codigo);
        intentosClaveSupervisor = 0;
        mensajeT("Autorizado por " + s.nombre + ". Quedo registrado.", msgLargo);
        liberarExigencia(muestraFactura());
    }

    /** Evento de campo a la cola de envio (solo API v1; en el modo anterior queda en RESUMENTIEMPO). */
    private void registrarEvento(String tipo, String codCuenta, String anno, String mes, java.util.Map<String, Object> datos) {
        registrarEvento(EventoMovil.nuevoUid(), tipo, codCuenta, anno, mes, datos);
    }

    /** Con uid propio cuando otro dato lo referencia (la busqueda desde la secuencia, el contenedor desde sus cuentas). */
    private void registrarEvento(String uid, String tipo, String codCuenta, String anno, String mes, java.util.Map<String, Object> datos) {
        try {
            if (!ConfigSync.modoRest(this)) return;
            Location pos = posicionVigente() ? ultimaPosicionEvento : null;
            ColaEnvioSqlite.de(this).encolar(ColaEnvio.EVENTO, uid, EventoMovil.armar(uid, tipo, codCuenta, anno, mes,
                    System.currentTimeMillis(), pos == null ? null : pos.getLatitude(), pos == null ? null : pos.getLongitude(), datos), null);
            SincronizacionService.solicitar(this);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]registrarEvento(" + tipo + ") " + e.getMessage());
        }
    }

    // ======================================================================== mensajeria y codigos de supervisor
    //
    // Bandeja: el servicio de sincronizacion baja los mensajes de la oficina (BandejaMensajes); el icono de chat
    // muestra cuantos hay sin leer. Al abrir la bandeja se marcan leidos (evento mensaje_leido) y desde ahi el
    // tecnico escribe a su supervisor (evento mensaje_tecnico). Codigos: el supervisor genera en la web un codigo
    // de 6 digitos para el tecnico y la cuenta; se valida aqui sin senal (CodigoSupervisor) o, si este equipo aun
    // no tiene las claves, contra el servidor.

    private TextView txtMensajesNoLeidos;
    private BandejaMensajes bandejaMensajes;
    private CodigoSupervisor codigosSupervisor;
    /** Codigo de un solo uso con que se autorizo (va en el evento); "" = clave de LECTOR.TXT. */
    private String codigoAutorizacion = "";

    private BandejaMensajes bandeja() {
        if (bandejaMensajes == null) bandejaMensajes = new BandejaMensajes(getFilesDir());
        return bandejaMensajes;
    }

    private CodigoSupervisor codigosSupervisor() {
        if (codigosSupervisor == null) codigosSupervisor = new CodigoSupervisor(AlmacenEstado.de(this, "codigos_supervisor"));
        return codigosSupervisor;
    }

    private void actualizarBadgeMensajes() {
        if (txtMensajesNoLeidos == null || imagenChat == null) return;
        int n = bandeja().noLeidos();
        txtMensajesNoLeidos.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
        txtMensajesNoLeidos.setText(n > 99 ? "99+" : String.valueOf(n));
        if (n > 0) pintarChat(R.drawable.chat_msg_si);
        actualizarBannerMensaje(n);
    }

    private TextView txtBannerMensaje;

    /**
     * Franja bajo la barra: el ultimo mensaje que la oficina le envio al tecnico, desplazandose como el banner del
     * ingreso. Sin leer va en amarillo; tocarla abre la bandeja (y quedan leidos).
     */
    private void actualizarBannerMensaje(int noLeidos) {
        if (txtBannerMensaje == null) {
            txtBannerMensaje = findViewById(R.id.txtBannerMensaje);
            if (txtBannerMensaje == null) return;
            View franja = findViewById(R.id.franjaMensaje);
            if (franja != null) franja.setOnClickListener(v -> abrirBandeja());
        }
        java.util.List<BandejaMensajes.Mensaje> lista = bandeja().todos();
        String texto;
        if (lista.isEmpty()) {
            texto = "Sin mensajes de la oficina";
        } else {
            BandejaMensajes.Mensaje m = lista.get(0);
            StringBuilder b = new StringBuilder(noLeidos > 0 ? "NUEVO · " : "");
            String de = m.nombre != null && !m.nombre.trim().isEmpty() ? m.nombre.trim() : "Oficina";
            b.append(de).append(": ");
            if (m.asunto != null && !m.asunto.trim().isEmpty()) b.append(m.asunto.trim()).append(" — ");
            b.append(m.texto == null ? "" : m.texto.replace('\n', ' ').trim());
            texto = b.toString();
        }
        View franja = findViewById(R.id.franjaMensaje);
        boolean nuevo = noLeidos > 0;
        if (franja != null) franja.setBackgroundColor(colorLec(nuevo ? R.color.lec_banner_nuevo : R.color.lec_banner));
        txtBannerMensaje.setTextColor(colorLec(nuevo ? R.color.lec_banner_nuevo_texto : R.color.lec_banner_texto));
        if (!texto.contentEquals(txtBannerMensaje.getText())) txtBannerMensaje.setText(texto);
        txtBannerMensaje.setSelected(true); // el marquee solo corre con la vista seleccionada
    }

    private void abrirBandeja() {
        java.util.List<BandejaMensajes.Mensaje> lista = bandeja().todos();
        LinearLayout caja = DialogosLectura.cuerpo(this);
        if (lista.isEmpty()) {
            if (ConfigSync.modoRest(this)) {
                DialogosLectura.estado(caja, "No hay mensajes de la oficina.",
                        "Si su supervisor le escribe, el mensaje aparece aquí y en el banner de Lectura.");
            } else {
                DialogosLectura.estado(caja, "La bandeja requiere el envío por API (v1).", null);
            }
        } else {
            int nuevos = 0;
            for (BandejaMensajes.Mensaje m : lista) if (!m.leido) nuevos++;
            DialogosLectura.nota(caja, (nuevos > 0 ? (nuevos == 1 ? "1 nuevo. " : nuevos + " nuevos. ") : "")
                    + "Los mensajes llegan en cada sincronización.");
        }
        for (BandejaMensajes.Mensaje m : lista) {
            String de = m.nombre != null && !m.nombre.trim().isEmpty() ? m.nombre.trim() : "Oficina";
            DialogosLectura.tarjetaMensaje(caja, !m.leido, m.asunto.isEmpty() ? "Sin asunto" : m.asunto,
                    de + " · " + m.enviado, m.texto);
        }
        DialogosLectura.builder(this)
                .setTitle("Mensajes de la oficina")
                .setView(DialogosLectura.desplazable(caja))
                .setPositiveButton("Cerrar", null)
                .setNeutralButton("Escribir a la oficina", (d, w) -> escribirAOficina())
                .show();

        java.util.List<Long> leidos = bandeja().marcarLeidos();
        if (!leidos.isEmpty()) {
            java.util.Map<String, Object> datos = new java.util.LinkedHashMap<>();
            datos.put("ids", leidos);
            registrarEvento(EventoMovil.MENSAJE_LEIDO, "", infoClienteEntrada.gettablaEntradaClientes_anio().trim(),
                    infoClienteEntrada.gettablaEntradaClientes_mes().trim(), datos);
            escribeResumenTiempo(";MENSAJES LEIDOS;" + getPhoneDate() + "-" + getPhoneHour() + ";" + leidos);
        }
        actualizarBadgeMensajes();
    }

    private void escribirAOficina() {
        if (!ConfigSync.modoRest(this)) {
            mensajeT("Los mensajes a la oficina requieren el envio por API (v1).", msgLargo);
            return;
        }
        LinearLayout caja = DialogosLectura.cuerpo(this);
        final String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        String medidorMensaje = "";
        try {
            medidorMensaje = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim();
        } catch (Exception ignored) {
        }
        DialogosLectura.contexto(caja, "Llega a su supervisor",
                "Se adjunta la cuenta en pantalla: " + DialogosLectura.lineaCliente(cuenta, medidorMensaje).replace("Cta ", ""));
        final EditText txtAsunto = DialogosLectura.campo(caja, "Asunto", true, null, android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 120);
        DialogosLectura.conContador(txtAsunto, 120);
        final EditText txtTexto = DialogosLectura.campo(caja, "Mensaje", false, null, android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 1000);
        DialogosLectura.conContador(txtTexto, 1000);
        txtTexto.setMinLines(4);
        txtTexto.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        final androidx.appcompat.app.AlertDialog dlg = DialogosLectura.builder(this)
                .setTitle("Mensaje a la oficina")
                .setView(DialogosLectura.desplazable(caja))
                .setPositiveButton("Enviar mensaje", null)
                .setNegativeButton("Cancelar", null)
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String texto = txtTexto.getText().toString().trim();
            if (texto.isEmpty()) {
                DialogosLectura.mostrarError(txtTexto, "Escriba el mensaje.");
                return;
            }
            java.util.Map<String, Object> datos = new java.util.LinkedHashMap<>();
            datos.put("asunto", txtAsunto.getText().toString().trim());
            datos.put("texto", texto);
            registrarEvento(EventoMovil.MENSAJE_TECNICO, codCuentaActual(), infoClienteEntrada.gettablaEntradaClientes_anio().trim(),
                    infoClienteEntrada.gettablaEntradaClientes_mes().trim(), datos);
            escribeResumenTiempo(cuenta + ";MENSAJE A LA OFICINA;" + getPhoneDate() + "-" + getPhoneHour());
            dlg.dismiss();
            mensajeT("Mensaje enviado. Llega a la oficina en la próxima sincronización.", msgMedio);
        }));
        dlg.show();
    }

    /**
     * Codigo de un solo uso digitado en la autorizacion del supervisor: primero sin senal con las claves del equipo;
     * si el equipo nunca las bajo, contra el servidor (en segundo plano, con el dialogo abierto).
     */
    private void validarCodigoUnico(final FotoObligatoria g, final FotoObligatoria.Pendiente p, final String codigo,
                                    final androidx.appcompat.app.AlertDialog dlg, final EditText campo) {
        CodigoSupervisor.Clave k = codigosSupervisor().validar(codigo, p.codCuenta, System.currentTimeMillis());
        if (k != null) {
            aplicarCodigoUnico(g, p, codigo, k.supervisor, k.nombre, dlg);
            return;
        }
        if (codigosSupervisor().hayClaves() || !ConfigSync.modoRest(this)) {
            codigoUnicoRechazado(p, codigo, campo, codigosSupervisor().yaUsado(codigo, p.codCuenta)
                    ? "Ese codigo ya se uso en este equipo" : "Codigo incorrecto o vencido");
            return;
        }
        campo.setEnabled(false);
        mensajeT("Validando el codigo con el servidor...", msgCorto);
        final ConfigSync config = new ConfigSync(this);
        new Thread(() -> {
            ApiMovil api = new ApiMovil(config.baseApi());
            api.token(config.leer());
            ApiMovil.Respuesta r = config.baseApi().isEmpty() || config.leer() == null
                    ? new ApiMovil.Respuesta(ApiMovil.SIN_RED, null, "sin sesion") : api.validarCodigo(codigo, p.codCuenta);
            runOnUiThread(() -> {
                campo.setEnabled(true);
                if (r.ok() && r.campo("supervisor") != null) {
                    aplicarCodigoUnico(g, p, codigo, r.campo("supervisor"), r.campo("nombre") == null ? "" : r.campo("nombre"), dlg);
                } else if (r.codigo == 422 || r.codigo == 429) {
                    codigoUnicoRechazado(p, codigo, campo, r.codigo == 429 ? "Demasiados intentos: espere unos minutos"
                            : "Codigo incorrecto o vencido");
                } else {
                    codigoUnicoRechazado(p, codigo, campo, "Sin senal y sin claves en el equipo: use la clave del supervisor");
                }
            });
        }).start();
    }

    private void aplicarCodigoUnico(FotoObligatoria g, FotoObligatoria.Pendiente p, String codigo, String supervisor, String nombre,
                                    androidx.appcompat.app.AlertDialog dlg) {
        codigosSupervisor().marcarUsado(codigo, p.codCuenta);
        codigoAutorizacion = codigo;
        escribeResumenTiempo(p.cuenta + ";CODIGO DE SUPERVISOR;" + getPhoneDate() + "-" + getPhoneHour() + ";supervisor=" + supervisor);
        dlg.dismiss();
        ClaveSupervisor.Supervisor s = new ClaveSupervisor.Supervisor(supervisor, nombre);
        if (g == muestraFactura()) {
            autorizarSinMuestra(p, s);
        } else {
            autorizarSinFoto(p, s);
        }
    }

    private void codigoUnicoRechazado(FotoObligatoria.Pendiente p, String codigo, EditText campo, String motivo) {
        intentosClaveSupervisor++;
        escribeResumenTiempo(p.cuenta + ";CODIGO DE SUPERVISOR RECHAZADO;" + getPhoneDate() + "-" + getPhoneHour()
                + ";motivo=" + motivo + ";intento=" + intentosClaveSupervisor);
        campo.setText("");
        DialogosLectura.mostrarError(campo, motivo);
    }

    // ======================================================================== novedad: medidor encontrado
    //
    // Medidor que el tecnico encuentra y no corresponde a la cuenta o no esta en la ruta: marca, numero, lectura y
    // observacion, con foto (sufijo N) y posicion obligatorias. Viaja como evento novedad_medidor y queda en
    // DATOSDESALIDA/NOVEDADESMEDIDOR.SDA.

    private AlmacenEstado almacenNovedad() {
        return AlmacenEstado.de(this, "novedad_medidor");
    }

    private NovedadMedidor novedadPendiente() {
        return NovedadMedidor.leer(almacenNovedad());
    }

    private void registrarNovedadMedidor() {
        NovedadMedidor previa = novedadPendiente();
        if (previa != null) {
            dialogoFotoNovedad(previa);
            return;
        }
        if (!posicionVigente() || ultimaPosicionEvento == null) {
            mensajeT("Sin posicion GPS vigente: espere la senal (cielo abierto) antes de registrar la novedad.", msgLargo);
            return;
        }
        LinearLayout caja = DialogosLectura.cuerpo(this);
        final String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        String direccionNovedad = "";
        try {
            direccionNovedad = infoClienteEntrada.gettablaEntradaClientes_Direccion().trim();
        } catch (Exception ignored) {
        }
        DialogosLectura.texto(caja, "Medidor encontrado cerca de la cuenta " + cuenta
                + (direccionNovedad.isEmpty() ? "" : ", " + direccionNovedad) + ".");
        DialogosLectura.contexto(caja, null, "Después de guardar se abre la cámara para la foto del medidor.");
        final EditText txtNumero = DialogosLectura.campo(caja, "Número del medidor", false, null, android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS, NovedadMedidor.MAX_NUMERO);
        final EditText txtMarca = DialogosLectura.campo(caja, "Marca", false, null, android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS, NovedadMedidor.MAX_MARCA);
        final EditText txtLectura = DialogosLectura.campo(caja, "Lectura", false, "Lo que marca el medidor",
                android.text.InputType.TYPE_CLASS_NUMBER, NovedadMedidor.MAX_LECTURA);
        final EditText txtObs = DialogosLectura.campo(caja, "Observación", true, "Dónde estaba, estado del sello...",
                android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE, NovedadMedidor.MAX_OBSERVACION);
        txtObs.setMinLines(3);
        txtObs.setGravity(android.view.Gravity.TOP | android.view.Gravity.START);
        final TextView errNovedad = DialogosLectura.error(caja);

        final androidx.appcompat.app.AlertDialog dlg = DialogosLectura.builder(this)
                .setTitle("Medidor encontrado")
                .setView(DialogosLectura.desplazable(caja))
                .setCancelable(false)
                .setPositiveButton("Guardar y tomar foto", null)
                .setNegativeButton("Cancelar", null)
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            NovedadMedidor n = new NovedadMedidor();
            n.numero = txtNumero.getText().toString();
            n.marca = txtMarca.getText().toString();
            n.lectura = txtLectura.getText().toString();
            n.observacion = txtObs.getText().toString();
            n.cuentaReferencia = cuenta;
            n.codCuentaReferencia = codCuentaActual();
            n.anno = infoClienteEntrada.gettablaEntradaClientes_anio().trim();
            n.mes = infoClienteEntrada.gettablaEntradaClientes_mes().trim();
            Location pos = posicionVigente() ? ultimaPosicionEvento : null;
            if (pos != null) {
                n.lat = pos.getLatitude();
                n.lng = pos.getLongitude();
                n.precision = pos.hasAccuracy() ? (double) pos.getAccuracy() : null;
                n.proveedor = pos.getProvider() == null ? "" : pos.getProvider();
                n.posicionEdadSeg = Math.max(0, (android.os.SystemClock.elapsedRealtime() - ultimaPosicionRecibidaMs) / 1000);
            }
            n.creadaMs = System.currentTimeMillis();
            String error = n.validar();
            if (error != null) {
                mensajeT(error, msgMedio);
                // El mismo aviso en linea, bajo el campo al que se refiere (o al final si no es de un campo).
                String e = error.toLowerCase(java.util.Locale.ROOT);
                EditText campoError = e.contains("numero") ? txtNumero : e.contains("marca") ? txtMarca
                        : e.contains("lectura") ? txtLectura : e.contains("observacion") ? txtObs : null;
                if (campoError != null) {
                    DialogosLectura.mostrarError(campoError, error);
                } else {
                    DialogosLectura.mostrarError(errNovedad, error);
                }
                return;
            }
            n.guardar(almacenNovedad());
            escribeResumenTiempo(cuenta + ";NOVEDAD MEDIDOR;" + getPhoneDate() + "-" + getPhoneHour() + ";numero=" + n.numero.trim()
                    + ";lectura=" + n.lectura.trim());
            dlg.dismiss();
            tomarFotoNovedad(n);
        }));
        dlg.show();
    }

    private void tomarFotoNovedad(NovedadMedidor n) {
        try {
            ejecutarProcesoDeFoto(n.cuentaReferencia + "_" + n.mes, 1, tipoFotoDigital, 1, NovedadMedidor.SUFIJO_FOTO, 1);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]tomarFotoNovedad() " + e.getMessage());
            dialogoFotoNovedad(n);
        }
    }

    private void alVolverFotoNovedad(boolean valida) {
        NovedadMedidor n = novedadPendiente();
        if (n == null) return;
        if (!valida) {
            dialogoFotoNovedad(n);
            return;
        }
        String foto = nameForIntent;
        try {
            utils.EscribirLinea(new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/NOVEDADESMEDIDOR.SDA"),
                    n.lineaSda(foto, getPhoneDate() + " " + getPhoneHour()));
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]alVolverFotoNovedad() " + e.getMessage());
        }
        registrarEvento(EventoMovil.NOVEDAD_MEDIDOR, n.codCuentaReferencia, n.anno, n.mes, n.datos(foto));
        escribeResumenTiempo(n.cuentaReferencia + ";NOVEDAD MEDIDOR CON FOTO;" + getPhoneDate() + "-" + getPhoneHour() + ";foto=" + foto);
        NovedadMedidor.borrar(almacenNovedad());
        mensajeT("Novedad del medidor " + n.numero.trim() + " registrada", msgMedio);
    }

    private void dialogoFotoNovedad(final NovedadMedidor n) {
        if (isFinishing()) return;
        DialogosLectura.builder(this)
                .setTitle("Novedad sin foto")
                .setMessage("La novedad del medidor " + n.numero.trim() + " requiere la foto del medidor.")
                .setCancelable(false)
                .setPositiveButton("Tomar foto", (d, w) -> tomarFotoNovedad(n))
                .setNegativeButton("Descartar novedad", (d, w) -> {
                    escribeResumenTiempo(n.cuentaReferencia + ";NOVEDAD MEDIDOR DESCARTADA;" + getPhoneDate() + "-" + getPhoneHour()
                            + ";numero=" + n.numero.trim());
                    NovedadMedidor.borrar(almacenNovedad());
                })
                .show();
    }

    // ======================================================================== linterna

    private void prepararLinterna() {
        btnLinterna = (ImageButton) findViewById(R.id.btnLinterna);
        if (btnLinterna == null) return;
        linterna = new Linterna(this, encendida -> runOnUiThread(() -> pintarLinterna(encendida)));
        if (!linterna.disponible()) {
            btnLinterna.setVisibility(View.GONE);
            return;
        }
        pintarLinterna(false);
        btnLinterna.setOnClickListener(v -> {
            if (!linterna.alternar()) mensajeT("No se pudo cambiar la linterna (camara en uso)", msgCorto);
        });
        // Sacudir el celular prende o apaga la luz (dos sacudones seguidos).
        sacudida = new DetectorSacudida(this, () -> {
            if (camaraAbierta || linterna == null) return;
            if (linterna.alternar()) {
                getWindow().getDecorView().performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            }
        });
        sacudida.iniciar();
    }

    private DetectorSacudida sacudida;

    // ======================================================================== estado y avisos (lectura v2)

    private TextView txtCritica;
    private TextView txtAvisoDesviacion;
    private final Handler avisoHandler = new Handler(android.os.Looper.getMainLooper());
    private final Runnable ocultarAvisoRunnable = this::ocultarAvisoDesviacion;

    private int colorLec(int id) {
        return getResources().getColor(id, getTheme());
    }

    private void tintar(ImageView v, int colorId) {
        v.setImageTintList(android.content.res.ColorStateList.valueOf(colorLec(colorId)));
    }

    /** Antes imagenRed.setImageResource(redactiva / redinativa). */
    private void pintarRed(int recurso) {
        if (imagenRed == null) return;
        boolean activa = recurso == R.drawable.redactiva;
        imagenRed.setImageResource(R.drawable.ic_nav_wifi);
        tintar(imagenRed, activa ? R.color.lec_exito : R.color.lec_borde);
        imagenRed.setContentDescription(activa ? "Red activa" : "Sin red");
    }

    /** Antes imagenChat.setImageResource(chat_msg_si / chat_msg_no). */
    private void pintarChat(int recurso) {
        if (imagenChat == null) return;
        imagenChat.setImageResource(R.drawable.ic_lec_mensaje);
        tintar(imagenChat, recurso == R.drawable.chat_msg_si ? R.color.lec_primario : R.color.lec_texto2);
    }

    /** Antes imagenPrinter.setImageResource(impresora_ok521 / ok420 / ko / transparente). */
    private void pintarImpresora(int recurso) {
        if (imagenPrinter == null) return;
        if (recurso == android.R.color.transparent) {
            imagenPrinter.setImageDrawable(null);
            return;
        }
        boolean ok = recurso == R.drawable.impresora_ok521 || recurso == R.drawable.impresora_ok420;
        imagenPrinter.setImageResource(R.drawable.ic_nav_print);
        tintar(imagenPrinter, ok ? R.color.lec_exito : R.color.lec_error);
        imagenPrinter.setContentDescription(ok ? "Impresora conectada" : "Impresora sin conectar");
    }

    // ======================================================================== evaluar envios (API)

    /**
     * Evaluar no enviadas en modo API: lo que sigue en la cola del equipo y, contra la base de datos del
     * servidor, el respaldo completo (ENVIOSGPRS.SDA + CO_COBRO.SDA). El servidor guarda lo que le falte y
     * cuenta lo que ya tenia, igual que "Subir respaldo" en Pendientes de envio.
     */
    private void evaluarEnviosApi() {
        final ColaEnvioSqlite cola = ColaEnvioSqlite.de(this);
        final int pendientes = cola.contar(ColaEnvio.LIQUIDACION, ColaEnvio.PENDIENTE);
        final int rechazadas = cola.contar(ColaEnvio.LIQUIDACION, ColaEnvio.ERROR);
        DialogosLectura.builder(this)
                .setTitle("Evaluar envíos")
                .setMessage("Se compara lo leído en este equipo con lo que ya está en el servidor. "
                        + "Lo que falte queda guardado en el servidor.\n\nEn el equipo: " + pendientes
                        + " por enviar y " + rechazadas + " rechazadas.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Evaluar", (d, w) -> subirRespaldoEvaluacion(pendientes, rechazadas))
                .show();
    }

    private void subirRespaldoEvaluacion(final int pendientes, final int rechazadas) {
        final File envio = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOSGPRS.SDA");
        final File cobros = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/CO_COBRO.SDA");
        if (!envio.isFile() || envio.length() == 0) {
            mostrarResultadoEvaluacion("Todavía no hay lecturas tomadas en este equipo.", pendientes, rechazadas);
            return;
        }
        final ConfigSync cfg = new ConfigSync(this);
        if (cfg.baseApi().isEmpty()) {
            mostrarResultadoEvaluacion("No hay dirección del servidor configurada.", pendientes, rechazadas);
            return;
        }
        mensajeT("Comparando con el servidor…", msgMedio);
        new Thread(() -> {
            com.gselectroCaqueta.sync.MotorSincronizacion.Resumen r = new com.gselectroCaqueta.sync.MotorSincronizacion.Resumen();
            com.gselectroCaqueta.sync.MotorSincronizacion motor = new com.gselectroCaqueta.sync.MotorSincronizacion(
                    new ApiMovil(cfg.baseApi()), ColaEnvioSqlite.de(this), cfg, cfg, null);
            final ApiMovil.Respuesta resp = motor.subirRespaldo(envio, cobros, r);
            runOnUiThread(() -> {
                String texto;
                if (resp.ok()) {
                    texto = "Lecturas en el equipo: " + com.gselectroCaqueta.sync.Json.texto(resp.cuerpo, "lineas")
                            + "\nYa estaban en el servidor: " + com.gselectroCaqueta.sync.Json.texto(resp.cuerpo, "duplicados")
                            + "\nFaltaban y quedaron guardadas: " + com.gselectroCaqueta.sync.Json.texto(resp.cuerpo, "aceptados")
                            + "\nRechazadas por el servidor: " + com.gselectroCaqueta.sync.Json.texto(resp.cuerpo, "rechazados");
                } else if (resp.codigo == 0) {
                    texto = "Sin sesión con el servidor: " + resp.error + "\nIngrese de nuevo con su clave.";
                } else if (resp.codigo == ApiMovil.SIN_RED) {
                    texto = "Sin conexión con el servidor. Intente cuando tenga señal.";
                } else {
                    texto = "El servidor no pudo comparar las lecturas (" + resp + ").";
                }
                escribeResumenTiempo("Evaluar envios API: " + texto.replace("\n", " | ") + "|" + VariablesGlobales.registroactual);
                mostrarResultadoEvaluacion(texto, pendientes, rechazadas);
            });
        }).start();
    }

    private void mostrarResultadoEvaluacion(String texto, int pendientes, int rechazadas) {
        String cola = pendientes == 0 && rechazadas == 0 ? "\n\nNo queda nada por enviar en el equipo."
                : "\n\nEn el equipo: " + pendientes + " por enviar (salen solas) y " + rechazadas + " rechazadas.";
        DialogosLectura.builder(this)
                .setTitle("Resultado de la evaluación")
                .setMessage(texto + cola)
                .setPositiveButton("Aceptar", null)
                .show();
    }

    // Tipo de critica para el aviso: icono y color segun lo que paso con la lectura.
    private static final int CRIT_ALTA = 0, CRIT_MENOR = 1, CRIT_BAJA = 2, CRIT_IGUAL = 3;

    private void marcarCritica(int recurso) {
        if (imagenLiquid_3 != null) imagenLiquid_3.setImageResource(recurso);
        final String corto, titulo;
        final int tipo;
        if (recurso == R.drawable.imagen_consumoalto) {
            corto = "Consumo alto"; titulo = "Consumo alto"; tipo = CRIT_ALTA;
        } else if (recurso == R.drawable.imagen_negativo) {
            corto = "Menor a la anterior"; titulo = "Lectura menor a la anterior"; tipo = CRIT_MENOR;
        } else if (recurso == R.drawable.imagen_consumobajo) {
            corto = "Consumo bajo"; titulo = "Consumo bajo"; tipo = CRIT_BAJA;
        } else if (recurso == R.drawable.imagen_lecturasiguales) {
            corto = "Igual a la anterior"; titulo = "Lectura igual a la anterior"; tipo = CRIT_IGUAL;
        } else {
            corto = null; titulo = null; tipo = -1;
        }
        if (txtCritica != null) {
            if (corto == null) {
                txtCritica.setVisibility(View.GONE);
            } else {
                txtCritica.setText(corto);
                // Alta y giro/negativo en rojo, baja en amarillo, iguales en verde.
                int fondo = tipo == CRIT_BAJA ? R.drawable.bg_lec_chip_aviso
                        : tipo == CRIT_IGUAL ? R.drawable.bg_lec_chip_ok : R.drawable.bg_lec_chip_mal;
                txtCritica.setBackgroundResource(fondo);
                txtCritica.setTextColor(tipo == CRIT_BAJA ? colorLec(R.color.lec_aviso_texto) : Color.WHITE);
                txtCritica.setVisibility(View.VISIBLE);
            }
        }
        if (titulo == null) {
            ocultarAvisoDesviacion();
        } else if (indicadorManual == 0) { // en la liquidacion automatica no hay a quien avisar
            mostrarAvisoDesviacion(titulo, tipo);
        }
    }

    private void mostrarAvisoDesviacion(String titulo, int tipo) {
        if (txtAvisoDesviacion == null) return;
        final int fondo, icono, texto, colorIcono;
        switch (tipo) {
            case CRIT_ALTA:
                fondo = R.drawable.bg_lec_aviso_grave; icono = R.drawable.ic_lec_crit_alta;
                texto = 0xFF410E0B; colorIcono = colorLec(R.color.lec_error);
                break;
            case CRIT_MENOR:
                fondo = R.drawable.bg_lec_aviso_grave; icono = R.drawable.ic_lec_crit_menos;
                texto = 0xFF410E0B; colorIcono = colorLec(R.color.lec_error);
                break;
            case CRIT_BAJA:
                fondo = R.drawable.bg_lec_aviso; icono = R.drawable.ic_lec_crit_baja;
                texto = colorLec(R.color.lec_aviso_texto); colorIcono = texto;
                break;
            default: // CRIT_IGUAL
                fondo = R.drawable.bg_lec_aviso_ok; icono = R.drawable.ic_lec_crit_igual;
                texto = 0xFF06361A; colorIcono = colorLec(R.color.lec_exito);
        }
        txtAvisoDesviacion.setBackgroundResource(fondo);
        txtAvisoDesviacion.setTextColor(texto);
        txtAvisoDesviacion.setCompoundDrawablesRelativeWithIntrinsicBounds(icono, 0, 0, 0);
        txtAvisoDesviacion.setCompoundDrawableTintList(android.content.res.ColorStateList.valueOf(colorIcono));
        android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder(titulo);
        sb.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), 0, titulo.length(), 0);
        sb.setSpan(new android.text.style.RelativeSizeSpan(1.25f), 0, titulo.length(), 0);
        sb.append("\nVerifique la lectura en el medidor");
        txtAvisoDesviacion.setText(sb);
        avisoHandler.removeCallbacks(ocultarAvisoRunnable);
        if (txtAvisoDesviacion.getVisibility() != View.VISIBLE) {
            txtAvisoDesviacion.setAlpha(0f);
            txtAvisoDesviacion.setTranslationY(24f);
            txtAvisoDesviacion.setVisibility(View.VISIBLE);
            txtAvisoDesviacion.animate().alpha(1f).translationY(0f).setDuration(180).start();
        }
        if (tipo == CRIT_ALTA || tipo == CRIT_MENOR) {
            txtAvisoDesviacion.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
        }
        avisoHandler.postDelayed(ocultarAvisoRunnable, 4500);
    }

    private void ocultarAvisoDesviacion() {
        avisoHandler.removeCallbacks(ocultarAvisoRunnable);
        if (txtAvisoDesviacion == null || txtAvisoDesviacion.getVisibility() != View.VISIBLE) return;
        txtAvisoDesviacion.animate().alpha(0f).setDuration(150)
                .withEndAction(() -> txtAvisoDesviacion.setVisibility(View.GONE)).start();
    }

    private void pintarLinterna(boolean encendida) {
        if (btnLinterna == null) return;
        btnLinterna.setBackgroundResource(encendida ? R.drawable.bg_lec_accion_on : R.drawable.bg_lec_accion);
        int color = getResources().getColor(encendida ? R.color.lec_texto : R.color.lec_primario, getTheme());
        btnLinterna.setImageTintList(android.content.res.ColorStateList.valueOf(color));
        btnLinterna.setContentDescription(encendida ? "Apagar linterna" : "Encender linterna");
    }

    private void apagarLinterna() {
        if (linterna != null) linterna.apagar();
    }

    // ======================================================================== recorrido: secuencia, busquedas, contenedores
    //
    // Materia prima del reordenamiento de rutas (SecuenciaCampo): como llego la pantalla a cada cuenta, de que cuenta
    // venia el tecnico, cuanto salto en el orden de la ruta, que busco y que medidores estan en un mismo contenedor.
    // Todo queda en RESUMENTIEMPO.SDA y viaja como evento (secuencia, busqueda, contenedor).

    private SecuenciaCampo secuencia;
    /** Primero / ultimo: la llegada que debe quedar cuando avanzar/retroceder la ejecuten por ellos. */
    private String llegadaForzada = null;
    private TextView txtContenedor;

    private SecuenciaCampo secuencia() {
        if (secuencia == null) secuencia = new SecuenciaCampo(AlmacenEstado.de(this, "secuencia_campo"));
        return secuencia;
    }

    private void marcarLlegada(String porDefecto) {
        String tipo = llegadaForzada != null ? llegadaForzada : porDefecto;
        llegadaForzada = null;
        try {
            secuencia().llegada(tipo, infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim(), System.currentTimeMillis());
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]marcarLlegada() " + e.getMessage());
        }
    }

    private static String criterioBusqueda(int tipo) {
        switch (tipo) {
            case 1: return "medidor";
            case 2:
            case 6: return "cuenta";
            case 4: return "direccion";
            case 5: return "nombre";
            default: return "otro_" + tipo;
        }
    }

    /** Fin de una busqueda que abrio el tecnico (las internas de la app no cuentan). */
    private void registrarResultadoBusqueda(boolean encontrada, boolean cancelada) {
        try {
            if (!secuencia().busquedaEnCurso()) return;
            String uid = EventoMovil.nuevoUid();
            String cuenta = encontrada ? infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() : "";
            java.util.Map<String, Object> datos = secuencia().terminarBusqueda(uid,
                    cancelada ? "cancelada" : criterioBusqueda(VariablesGlobales.tipodebusqueda),
                    cancelada ? "" : VariablesGlobales.datodebusqueda, encontrada, cuenta,
                    encontrada ? variables.clienteactual : -1, System.currentTimeMillis());
            escribeResumenTiempo((encontrada ? cuenta : String.valueOf(datos.get("desde_cuenta"))) + ";BUSQUEDA;" + getPhoneDate() + "-" + getPhoneHour()
                    + ";desde=" + datos.get("desde_cuenta") + ";criterio=" + datos.get("criterio")
                    + ";encontrada=" + encontrada + ";salto=" + datos.get("salto") + ";seg=" + datos.get("segundos"));
            // Cuenta en pantalla: la encontrada, o la de partida si no encontro (sirve para ubicar el ciclo).
            registrarEvento(uid, EventoMovil.BUSQUEDA, codCuentaActual(),
                    infoClienteEntrada.gettablaEntradaClientes_anio().trim(), infoClienteEntrada.gettablaEntradaClientes_mes().trim(), datos);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]registrarResultadoBusqueda() " + e.getMessage());
        }
    }

    /** La cuenta en pantalla quedo leida (o con causal): un paso del recorrido. */
    private void registrarSecuenciaLectura() {
        try {
            if (indicadorManual != 0) return; // liquidacion automatica: no es recorrido en terreno
            Location pos = posicionVigente() ? ultimaPosicionEvento : null;
            String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
            SecuenciaCampo.Punto p = new SecuenciaCampo.Punto(cuenta, codCuentaActual(), variables.clienteactual,
                    infoClienteEntrada.gettablaEntradaClientes_Ruta(), infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador(),
                    System.currentTimeMillis(),
                    pos == null ? null : pos.getLatitude(), pos == null ? null : pos.getLongitude(),
                    pos != null && pos.hasAltitude() ? pos.getAltitude() : null);
            boolean causal = !infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().isEmpty();
            java.util.Map<String, Object> datos = secuencia().registrarLectura(p, causal);
            if (datos != null) {
                escribeResumenTiempo(cuenta + ";SECUENCIA;" + getPhoneDate() + "-" + getPhoneHour()
                        + ";anterior=" + datos.get("cuenta_anterior") + ";salto=" + datos.get("salto")
                        + ";seg=" + datos.get("segundos_desde_anterior") + ";llegada=" + datos.get("llegada")
                        + (datos.containsKey("contenedor_id") ? ";contenedor=" + datos.get("contenedor_id") : ""));
                registrarEvento(EventoMovil.SECUENCIA, p.codCuenta, infoClienteEntrada.gettablaEntradaClientes_anio().trim(),
                        infoClienteEntrada.gettablaEntradaClientes_mes().trim(), datos);
            }
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]registrarSecuenciaLectura() " + e.getMessage());
        } finally {
            actualizarChipContenedor();
        }
    }

    // ---------------------------------------------------------------- contenedores

    private void prepararChipContenedor() {
        txtContenedor = (TextView) findViewById(R.id.txtContenedor);
        if (txtContenedor != null) txtContenedor.setOnClickListener(v -> alternarContenedor());
        actualizarChipContenedor();
    }

    private void actualizarChipContenedor() {
        if (txtContenedor == null) return;
        runOnUiThread(() -> {
            if (secuencia().contenedorActivo()) {
                int n = secuencia().cuentasContenedor().size();
                txtContenedor.setText("CONTENEDOR EN CURSO · " + n + " medidor(es) · tocar para cerrar");
                txtContenedor.setVisibility(View.VISIBLE);
            } else {
                txtContenedor.setVisibility(View.GONE);
            }
        });
    }

    /** Menu: Iniciar / Cerrar contenedor. Todo lo leido en medio queda como un mismo banco de medidores. */
    private void alternarContenedor() {
        if (!secuencia().contenedorActivo()) {
            DialogosLectura.builder(this)
                    .setTitle("Iniciar contenedor")
                    .setMessage("Las cuentas que lea desde ahora quedarán agrupadas en un mismo contenedor (banco de medidores) "
                            + "hasta que lo cierre.")
                    .setPositiveButton("Iniciar contenedor", (d, w) -> {
                        Location pos = posicionVigente() ? ultimaPosicionEvento : null;
                        String id = EventoMovil.nuevoUid();
                        secuencia().iniciarContenedor(id, System.currentTimeMillis(),
                                pos == null ? null : pos.getLatitude(), pos == null ? null : pos.getLongitude());
                        escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";CONTENEDOR INICIO;"
                                + getPhoneDate() + "-" + getPhoneHour() + ";id=" + id);
                        actualizarChipContenedor();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            return;
        }
        final int n = secuencia().cuentasContenedor().size();
        if (n < SecuenciaCampo.MIN_CUENTAS_CONTENEDOR) {
            androidx.appcompat.app.AlertDialog descartar = DialogosLectura.builder(this)
                    .setTitle("Descartar contenedor")
                    .setMessage("Un contenedor necesita al menos " + SecuenciaCampo.MIN_CUENTAS_CONTENEDOR + " medidores y este tiene "
                            + n + ". ¿Lo descarta?")
                    .setPositiveButton("Descartar", (d, w) -> cerrarContenedor(false))
                    .setNegativeButton("Seguir leyendo", null)
                    .show();
            DialogosLectura.peligro(descartar, DialogInterface.BUTTON_POSITIVE);
            return;
        }
        LinearLayout cuerpoContenedor = DialogosLectura.cuerpo(this);
        DialogosLectura.texto(cuerpoContenedor, "Se agrupan " + n + " medidores en el contenedor.");
        java.util.List<String> cuentasCont = secuencia().cuentasContenedor();
        if (!cuentasCont.isEmpty()) {
            java.util.List<String[]> filasCont = new java.util.ArrayList<>();
            filasCont.add(new String[]{"Primero", "Cta " + cuentasCont.get(0)});
            filasCont.add(new String[]{"Último", "Cta " + cuentasCont.get(cuentasCont.size() - 1)});
            DialogosLectura.datos(cuerpoContenedor, filasCont);
        }
        DialogosLectura.builder(this)
                .setTitle("Cerrar contenedor")
                .setView(DialogosLectura.desplazable(cuerpoContenedor))
                .setPositiveButton("Cerrar contenedor", (d, w) -> cerrarContenedor(true))
                .setNegativeButton("Seguir leyendo", null)
                .show();
    }

    private void cerrarContenedor(boolean registrar) {
        try {
            java.util.Map<String, Object> datos = secuencia().cerrarContenedor(System.currentTimeMillis());
            if (datos == null) return;
            escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";CONTENEDOR "
                    + (registrar ? "CIERRE" : "DESCARTADO") + ";" + getPhoneDate() + "-" + getPhoneHour()
                    + ";id=" + datos.get("contenedor_id") + ";cuentas=" + datos.get("cuentas"));
            if (registrar) {
                java.util.List<?> cuentas = (java.util.List<?>) datos.get("cuentas");
                registrarEvento(String.valueOf(datos.get("contenedor_id")), EventoMovil.CONTENEDOR,
                        cuentas == null || cuentas.isEmpty() ? "" : String.valueOf(cuentas.get(0)),
                        infoClienteEntrada.gettablaEntradaClientes_anio().trim(), infoClienteEntrada.gettablaEntradaClientes_mes().trim(), datos);
                mensajeT("Contenedor cerrado: " + datos.get("n") + " medidores", msgMedio);
            }
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]cerrarContenedor() " + e.getMessage());
        } finally {
            actualizarChipContenedor();
        }
    }

    // ======================================================================== nota de factura retenida
    //
    // El tecnico recoge la factura (por ejemplo, metio la lectura en la cuenta que no era) y entrega el "Soporte de no
    // entrega de factura al usuario", que antes llenaba a mano en el talonario. Queda en RETENIDAS.SDA, en RESUMENTIEMPO,
    // como evento factura_retenida (la cuenta sale del calculo del reordenamiento) y se imprime con NOTA_RETENCION.CPCL.

    private AlmacenEstado estadoNotas;

    private AlmacenEstado estadoNotas() {
        if (estadoNotas == null) estadoNotas = AlmacenEstado.de(this, "nota_retencion");
        return estadoNotas;
    }

    private void generarNotaRetenida() {
        try {
            abrirArchivosDeFacturacion();
            final String cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
            final String lecturaSistema = infoRegistroSalida.gettablaRegistroSalida_LECTURATOMADA().trim();
            if (lecturaSistema.isEmpty() || lecturaSistema.replace("0", "").isEmpty()) {
                mensajeT("La cuenta " + cuenta + " no tiene lectura tomada: no hay factura que retener.", msgLargo);
                return;
            }
            final String codCuenta = codCuentaActual();
            String previa = estadoNotas().leer("cuenta." + codCuenta);
            if (previa != null && !previa.isEmpty()) {
                final String[] p = previa.split("\\|", 2);
                DialogosLectura.builder(this)
                        .setTitle("Nota de factura retenida")
                        .setMessage("La cuenta " + cuenta + " ya tiene la nota No. " + p[0] + ". ¿La reimprime o hace una nota nueva?")
                        .setPositiveButton("Reimprimir", (d, w) -> reimprimirNota(p.length > 1 ? p[1] : ""))
                        .setNeutralButton("Nota nueva", (d, w) -> mostrarFormularioNota(cuenta, codCuenta, lecturaSistema))
                        .setNegativeButton("Cancelar", null)
                        .show();
                return;
            }
            mostrarFormularioNota(cuenta, codCuenta, lecturaSistema);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]generarNotaRetenida() " + e.getMessage());
            mensajeT("No se pudo abrir la nota de factura retenida", msgMedio);
        } finally {
            cerrarArchivosSiNoHayPendiente();
        }
    }

    private void mostrarFormularioNota(final String cuenta, final String codCuenta, final String lecturaSistema) {
        LinearLayout caja = DialogosLectura.cuerpo(this);
        DialogosLectura.contexto(caja, "Cuenta " + cuenta, "Lectura en la terminal " + lecturaSistema);

        DialogosLectura.subtitulo(caja, "Motivo");
        final android.widget.RadioGroup motivos = new android.widget.RadioGroup(this);
        for (int i = 0; i < NotaRetencion.MOTIVOS.length; i++) {
            android.widget.RadioButton rb = DialogosLectura.opcionLista(this, NotaRetencion.MOTIVOS[i][1]);
            rb.setId(1000 + i);
            motivos.addView(rb);
        }
        caja.addView(motivos);
        final TextView errMotivo = DialogosLectura.error(caja);

        final EditText txtOtros = DialogosLectura.campo(caja, "Describa el motivo", false, "Por ejemplo: error de lectura",
                android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, 40);
        DialogosLectura.conContador(txtOtros, 40);
        txtOtros.setEnabled(false);
        DialogosLectura.grupo(txtOtros).setVisibility(View.GONE);
        motivos.setOnCheckedChangeListener((g, id) -> {
            boolean otros = id == 1000 + NotaRetencion.MOTIVOS.length - 1;
            txtOtros.setEnabled(otros);
            DialogosLectura.grupo(txtOtros).setVisibility(otros ? View.VISIBLE : View.GONE);
            DialogosLectura.mostrarError(errMotivo, null);
            if (otros) txtOtros.requestFocus();
        });

        final EditText txtLectura = DialogosLectura.campo(caja, "Lectura actual del medidor", false, "Lo que marca hoy el medidor",
                android.text.InputType.TYPE_CLASS_NUMBER, 0);

        final EditText txtTelefono = DialogosLectura.campo(caja, "Teléfono", true, "7 a 10 dígitos",
                android.text.InputType.TYPE_CLASS_PHONE, 0);

        final EditText txtFecha = DialogosLectura.campo(caja, "Corregida desde", true, "dd/mm/aaaa",
                android.text.InputType.TYPE_CLASS_TEXT, 0);
        txtFecha.setFocusable(false);
        txtFecha.setOnClickListener(v -> {
            java.util.Calendar c = java.util.Calendar.getInstance();
            new android.app.DatePickerDialog(this, (dp, y, m, d) -> txtFecha.setText(
                    String.format(java.util.Locale.ROOT, "%02d/%02d/%04d", d, m + 1, y)),
                    c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH)).show();
        });
        DialogosLectura.nota(caja, "Fecha desde la que la factura sale corregida.");
        final TextView errNota = DialogosLectura.error(caja);

        final androidx.appcompat.app.AlertDialog dlg = DialogosLectura.builder(this)
                .setTitle("Nota de factura retenida")
                .setView(DialogosLectura.desplazable(caja))
                .setCancelable(false)
                .setPositiveButton("Imprimir nota", null)
                .setNegativeButton("Cancelar", null)
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            NotaRetencion nota = new NotaRetencion();
            int sel = motivos.getCheckedRadioButtonId() - 1000;
            nota.motivo = sel >= 0 && sel < NotaRetencion.MOTIVOS.length ? NotaRetencion.MOTIVOS[sel][0] : "";
            nota.otros = txtOtros.getText().toString();
            nota.lectura = txtLectura.getText().toString();
            nota.telefono = txtTelefono.getText().toString();
            nota.fechaEntrega = txtFecha.getText().toString();
            String error = nota.validar(System.currentTimeMillis());
            if (error != null) {
                mensajeT(error, msgMedio);
                // El mismo aviso en linea, junto a lo que hay que corregir.
                String e = error.toLowerCase(java.util.Locale.ROOT);
                if (e.contains("otros")) {
                    DialogosLectura.mostrarError(txtOtros, error);
                } else if (e.contains("motivo")) {
                    DialogosLectura.mostrarError(errMotivo, error);
                } else if (e.contains("lectura")) {
                    DialogosLectura.mostrarError(txtLectura, error);
                } else if (e.contains("teléfono")) {
                    DialogosLectura.mostrarError(txtTelefono, error);
                } else if (e.contains("fecha")) {
                    DialogosLectura.mostrarError(txtFecha, error);
                } else {
                    DialogosLectura.mostrarError(errNota, error);
                }
                return;
            }
            dlg.dismiss();
            registrarNotaRetenida(nota, cuenta, codCuenta, lecturaSistema);
        }));
        dlg.show();
    }

    private void registrarNotaRetenida(NotaRetencion nota, String cuenta, String codCuenta, String lecturaSistema) {
        try {
            abrirArchivosDeFacturacion();
            String lectorCodigo = lector == null ? "" : lector.trim();
            int seq = 1;
            try {
                seq = Integer.parseInt(String.valueOf(estadoNotas().leer("seq." + lectorCodigo))) + 1;
            } catch (NumberFormatException ignorado) {
            }
            estadoNotas().guardar("seq." + lectorCodigo, String.valueOf(seq));

            nota.consecutivo = (lectorCodigo.isEmpty() ? "" : lectorCodigo + "-") + String.format(java.util.Locale.ROOT, "%05d", seq);
            nota.cuenta = cuenta;
            nota.codCuenta = codCuenta;
            nota.nombre = infoClienteEntrada.gettablaEntradaClientes_Nombre().trim();
            nota.direccion = infoClienteEntrada.gettablaEntradaClientes_Direccion().trim();
            nota.medidor = infoRegistroEntrada.gettablaRegistroDeEntrada_nrocontador().trim();
            nota.fechaMs = System.currentTimeMillis();
            nota.lecturaSistema = lecturaSistema;
            nota.lectorCodigo = lectorCodigo;
            nota.lectorNombre = VariablesGlobales.getNombreLectorPDA() == null ? "" : VariablesGlobales.getNombreLectorPDA().trim();

            // Respaldo en la terminal, aunque no haya red ni impresora.
            java.io.File sda = new java.io.File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/RETENIDAS.SDA");
            try (java.io.Writer w = new java.io.OutputStreamWriter(new java.io.FileOutputStream(sda, true), java.nio.charset.StandardCharsets.ISO_8859_1)) {
                w.write(nota.lineaSda() + "\r\n");
            }
            escribeResumenTiempo(cuenta + ";FACTURA RETENIDA;" + getPhoneDate() + "-" + getPhoneHour() + ";nota=" + nota.consecutivo
                    + ";motivo=" + nota.motivo + ";lectura_nota=" + nota.lectura + ";lectura_sistema=" + lecturaSistema);
            registrarEvento(EventoMovil.FACTURA_RETENIDA, codCuenta, infoClienteEntrada.gettablaEntradaClientes_anio().trim(),
                    infoClienteEntrada.gettablaEntradaClientes_mes().trim(), nota.datosEvento());

            java.io.File lbl = escribirNota(nota);
            estadoNotas().guardar("cuenta." + codCuenta, nota.consecutivo + "|" + (lbl == null ? "" : lbl.getAbsolutePath()));
            boolean impresa = lbl != null && imprimirNota(lbl);
            mensajeT("Nota No. " + nota.consecutivo + " registrada" + (impresa ? "." : ". No se pudo imprimir: use de nuevo la opcion para reimprimirla."), msgLargo);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]registrarNotaRetenida() " + e.getMessage());
            mensajeT("Error al registrar la nota de factura retenida", msgMedio);
        } finally {
            cerrarArchivosSiNoHayPendiente();
        }
    }

    /** CPCL de la nota en LBLS/<cuenta>_NOTA_<consecutivo>.LOG (no viaja como LBL de factura). */
    private java.io.File escribirNota(NotaRetencion nota) {
        try {
            com.gselectroCaqueta.impresion.Plantilla.Resultado r = nota.renderizar(
                    new java.io.File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA"),
                    AjustesImpresora.leer(new java.io.File(VariablesGlobales.directorioactual + "/" + AjustesImpresora.ARCHIVO)));
            if (!r.faltantes().isEmpty()) {
                utils.Log(logfile, "[MenuDeLiquidacion]escribirNota(); claves sin dato: " + r.faltantes());
            }
            java.io.File dir = new java.io.File(VariablesGlobales.directorioactual + "/LBLS");
            if (!dir.isDirectory()) dir.mkdirs();
            java.io.File f = new java.io.File(dir, nota.cuenta + "_NOTA_" + nota.consecutivo.replace('-', '_') + ".LOG");
            try (java.io.OutputStream out = new java.io.FileOutputStream(f)) {
                out.write(r.cpcl().getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
            }
            return f;
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]escribirNota() " + e.getMessage());
            return null;
        }
    }

    private boolean imprimirNota(java.io.File lbl) {
        try {
            if (VariablesGlobales.habilitadaimpresora == 0) {
                mensajeT("La impresora esta deshabilitada", msgMedio);
                return false;
            }
            return enviarArchivoCpcl(lbl);
        } catch (Exception e) {
            utils.Log(logfile, "[MenuDeLiquidacion]imprimirNota() " + e.getMessage());
            return false;
        }
    }

    private void reimprimirNota(String ruta) {
        java.io.File f = new java.io.File(ruta == null ? "" : ruta);
        if (!f.isFile()) {
            mensajeT("No se encontro el archivo de la nota para reimprimir", msgMedio);
            return;
        }
        escribeResumenTiempo(f.getName() + ";REIMPRESION NOTA RETENIDA;" + getPhoneDate() + "-" + getPhoneHour());
        imprimirNota(f);
    }

    private void resetValidacionUbicacion() {
        estadoUbicacion = UBI_NO_VALIDADO;
        distanciaActualPredioMetros = -1f;
        intentosLecturaFueraRango = 0;  // reset al cambiar de predio
    }

    private void validarUbicacionContraPredioActual() {
        // Si ya se validó para este predio, no recalcular
        // El reset solo ocurre en avanzarRegistro/retrocedeRegistro
        if (estadoUbicacion != UBI_NO_VALIDADO) return;

        // Si la validación de distancia no es obligatoria, permitir sin restricción
        //if (!VariablesGlobales..distanciagps.trim().equals("1")) {
        if (encenderEstadoActualGPS == 0 || !posicionVigente()) {
            // Sin GPS, o la ultima posicion tiene mas de 2 minutos (seria la de otra cuenta): no se valida con ella.
            estadoUbicacion = UBI_SIN_GPS;
            return;
        }
        float precisionActual = posicionCalidad.precisionElegida();
        if (!Float.isNaN(precisionActual) && precisionActual > PosicionCalidad.RED_PRECISION_MAX) {
            // Posicion con mas de 100 m de error: no se evalua la distancia (nunca se bloquea por una estimacion dudosa).
            estadoUbicacion = UBI_SIN_GPS;
            return;
        }

        // Coordenadas del predio
        // cordenadax = Longitud, cordenaday = Latitud
        String cxStr = infoClienteEntrada.gettablaEntradaClientes_cordenadax().trim();
        String cyStr = infoClienteEntrada.gettablaEntradaClientes_cordenaday().trim();
        double lonPredio = coordenadaSegura(cxStr);
        double latPredio = coordenadaSegura(cyStr);

        if (latPredio == 0 && lonPredio == 0) {
            estadoUbicacion = UBI_SIN_COORDENADAS;
            return;
        }

        // Ubicación actual del dispositivo
        // coorTempLatitud tiene Longitud real, coorTempLongitud tiene Latitud real (invertido en muestraPosicionActual)
        String latStr = VariablesGlobales.coorTempLongitud.trim(); // ← esta es la Latitud real
        String lonStr = VariablesGlobales.coorTempLatitud.trim();  // ← esta es la Longitud real
        double latActual = coordenadaSegura(latStr);
        double lonActual = coordenadaSegura(lonStr);
        Log.e("errorDistPredio", latPredio + " data long =" + lonPredio + " Coord x2 =" +
                latActual+" Coordy2 = "+lonActual);

        if (latActual == 0 && lonActual == 0) {
            estadoUbicacion = UBI_SIN_GPS;
            return;
        }

        // Calcular distancia
        distanciaActualPredioMetros = (float) variables.evaluarDistanciaAlPredio(
                latActual, lonActual,    // dispositivo
                latPredio, lonPredio   // predio
        );

        if (distanciaActualPredioMetros <= radioPermitidoMetros()) {
            estadoUbicacion = UBI_DENTRO_RANGO;
        } else {
            estadoUbicacion = UBI_FUERA_RANGO;
        }
    }
    /** Ultima posicion del proveedor GPS en esta sesion: la usa ControlEntornoTerminal para comparar el reloj. */
    private Location ultimaPosicionGps;
    /** Aviso de bloqueo abierto: evita apilar dialogos si el tecnico insiste. */
    private androidx.appcompat.app.AlertDialog dialogoBloqueoEntorno;

    /**
     * EBSA: modo avion, ubicacion apagada o reloj manipulado bloquean la toma (lectura o causal). Solo en modo
     * manual: la liquidacion automatica por archivo no pasa por aqui. Ubicacion encendida sin señal no bloquea.
     */
    private boolean entornoPermiteLiquidar() {
        if (indicadorManual != 0) {
            return true;
        }
        ControlEntornoTerminal.Bloqueo bloqueo = ControlEntornoTerminal.evaluar(this, ultimaPosicionGps,
                VariablesGlobales.fechaproceso, pdrMotor != null && pdrMotor.vigente());
        if (bloqueo == null) {
            return true;
        }
        String cuenta = "";
        try {
            cuenta = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
        } catch (Exception ignored) {
        }
        utils.Log(logfile, "[MenuDeLiquidacion] Bloqueo de toma " + bloqueo.codigo + " cuenta " + cuenta
                + " | " + bloqueo.mensaje);
        escribeResumenTiempo(cuenta + ";BLOQUEO " + bloqueo.codigo + ";" + getPhoneDate() + "-" + getPhoneHour());
        mostrarBloqueoEntorno(bloqueo);
        return false;
    }

    private void mostrarBloqueoEntorno(ControlEntornoTerminal.Bloqueo bloqueo) {
        if (isFinishing() || (dialogoBloqueoEntorno != null && dialogoBloqueoEntorno.isShowing())) {
            return;
        }
        LinearLayout cuerpo = DialogosLectura.cuerpo(this);
        DialogosLectura.aviso(cuerpo, "La facturación está detenida.");
        DialogosLectura.texto(cuerpo, bloqueo.mensaje);
        String paso2;
        switch (bloqueo.codigo) {
            case "MODO_AVION":
                paso2 = "Desactive el modo avión.";
                break;
            case "SIN_UBICACION":
                paso2 = "Active la ubicación (GPS).";
                break;
            default:
                paso2 = "Active «Fecha y hora automáticas».";
                break;
        }
        DialogosLectura.subtitulo(cuerpo, "Cómo corregirlo");
        DialogosLectura.texto(cuerpo, "1. Toque «Ir a ajustes».\n2. " + paso2 + "\n3. Vuelva a la aplicación y siga con la lectura.");
        dialogoBloqueoEntorno = DialogosLectura.builder(this)
                .setTitle(bloqueo.titulo)
                .setView(DialogosLectura.desplazable(cuerpo))
                .setCancelable(false)
                .setPositiveButton("Ir a ajustes", (d, w) -> {
                    try {
                        startActivity(new Intent(bloqueo.accionAjustes));
                    } catch (Exception e) {
                        startActivity(new Intent(Settings.ACTION_SETTINGS));
                    }
                })
                .setNegativeButton("Cerrar", (d, w) -> d.dismiss())
                .show();
    }

    /** Vuelve a validar la distancia con la posicion actual, sin tocar los intentos. Devuelve el estado nuevo. */
    private int revalidarUbicacion() {
        estadoUbicacion = UBI_NO_VALIDADO;
        validarUbicacionContraPredioActual();
        return estadoUbicacion;
    }

    private boolean puedeContinuarConTomaLectura() {
        if (!entornoPermiteLiquidar()) {
            return false;
        }
        if (estadoUbicacion == UBI_DENTRO_RANGO
                || estadoUbicacion == UBI_SIN_COORDENADAS
                || estadoUbicacion == UBI_SIN_GPS) {
            return true;
        } else if (estadoUbicacion == UBI_FUERA_RANGO
                && revalidarUbicacion() != UBI_FUERA_RANGO) {
            return true; // con la posicion de ahora ya esta en rango (o no se puede evaluar)
        } else if (estadoUbicacion == UBI_FUERA_RANGO) {
            intentosLecturaFueraRango++;
            if (intentosLecturaFueraRango >= MAX_INTENTOS_FUERA_RANGO) {
                return true;
            } else {
                int intentosRestantes = MAX_INTENTOS_FUERA_RANGO - intentosLecturaFueraRango;
                mensajeT("Debe estar a menos de " + (int) radioPermitidoMetros()
                        + " metros del predio.\n"
                        + "Distancia actual: " + (int) distanciaActualPredioMetros + " metros.\n"
                        + "Intentos restantes: " + intentosRestantes, msgMedio);
                return false;
            }
        } else {
            // UBI_NO_VALIDADO → intentar validar ahora
            validarUbicacionContraPredioActual();
            if (estadoUbicacion == UBI_DENTRO_RANGO
                    || estadoUbicacion == UBI_SIN_COORDENADAS
                    || estadoUbicacion == UBI_SIN_GPS) {
                return true;
            }
            mensajeT("La ubicación aún no ha sido validada.\n"
                    + "Espere a que el GPS obtenga señal.", msgMedio);
            return false;
        }
    }
    //------------------------------------------------------------------------------------------------------------------------------------------------------------

    /**
     * Escribe el archivo de texto para el caso de supervisor (censo) y sus posiciones
     *
     * @param msg arma_cuentasGps:  [0] año ,[1] mes ,[2] contador [3] medidor  ,[4] cuenta,[5] ciclo
     */
    private void guardarCoordenadas(String msg) {
        String texto;

        try {
            /*segun la tabla posicionamiento la estructura es esta
             * serialPDA.PadRight(15, ' ') +  cuenta.PadLeft(9, '0') +
             * fecha + String.format("%1$12s", VariablesGlobales.coorTempLatitud) +
             * String.format("%1$12s", VariablesGlobales.coorTempLongitud) +
             * String.format("%1$2s", numeroDeSatelitesGPS.trim()) +
             * String.format("%1$-20s", fechayHoraReportadaGPS.trim()) +
             * "N"
             * */
            //Ma: Aqui se guardaba lo que era el archivo CUENTASGPS.SDA

//            texto = String.format("%1$9s", arma_cuentasGps[4]) + ";" +
//                    String.format("%1$12s", VariablesGlobales.coorTempLatitud) + ";" +
//                    String.format("%1$12s", VariablesGlobales.coorTempLongitud) + ";" +
//                    String.format("%1$2s", numeroDeSatelitesGPS.trim()) + ";" +
//                    variables.amd + ";" +
//                    variables.hm + ";" +
//                    String.format("%1$-20s", fechayHoraReportadaGPS.trim()) + ";" +
//                    String.format("%1$-12s", altitudReportadaGPS.trim()) + ";" +
//                    String.format("%1$-3s", arma_cuentasGps[5]) + ";" +
//                    arma_cuentasGps[0] + ";" +
//                    String.format("%1$2s", arma_cuentasGps[1].trim()).replace(" ", "0") + ";" +
//                    String.format("%1$-5s", arma_cuentasGps[2]) + ";" +
//                    String.format("%1$-16s", Ciclo + Municipio + Seccion + Division) + ";" +
//                    String.format("%1$11s", lector.trim()) + ";" +
//
//                    String.format("%1$12s", velocidadGPS.trim()) + ";" +
//                    String.format("%1$-200s", msg) + ";" +
//
//
            metodo = "ENVIOPOSICIONAMIENTO";
            TaskHelper.execute(new AsyncCallWS(), metodo);
//
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]guardarCoordenadas" + ex.toString());
        }
    }

    private int reportarDistancia() {
        String longitud;
        String latitud;
        try {
            Log.e("error", infoClienteEntrada.gettablaEntradaClientes_cordenadax().trim() + " data long0 " + infoClienteEntrada.gettablaEntradaClientes_cordenaday().trim());

            if (infoClienteEntrada.gettablaEntradaClientes_cordenadax().trim().equals(""))
                infoClienteEntrada.settablaEntradaClientes_cordenadax("0");
            if (infoClienteEntrada.gettablaEntradaClientes_cordenaday().trim().equals(""))
                infoClienteEntrada.settablaEntradaClientes_cordenaday("0");

            if (VariablesGlobales.coorTempLongitud.trim().equals("") || VariablesGlobales.coorTempLongitud.trim().equals("00"))//00 antes era "Desconocida"
                longitud = "0";
            else
                longitud = VariablesGlobales.coorTempLongitud.trim();

            if (VariablesGlobales.coorTempLatitud.trim().equals("") || VariablesGlobales.coorTempLatitud.trim().equals("00"))//antes era "Desconocida"
                latitud = "0";
            else
                latitud = VariablesGlobales.coorTempLatitud.trim();

            // proceso nuevo para validar las coordenadas mejorar
            int distancia = 999;
            Log.e("error", latitud + " data long " + longitud);
            distancia = (int) variables.evaluarDistanciaAlPredio(parseStringToDouble(latitud), parseStringToDouble(longitud), parseStringToDouble(infoClienteEntrada.gettablaEntradaClientes_cordenadax().trim()), parseStringToDouble(infoClienteEntrada.gettablaEntradaClientes_cordenaday().trim()));//[enerca]  parseStringToDouble(infoClienteEntrada.gettablaEntradaClientes_CORDENADAX().trim()), parseStringToDouble(infoClienteEntrada.gettablaEntradaClientes_CORDENADAY().trim()));

            infoClienteSalida.settablaClienteSalida_distanciacalculada(Integer.toString(distancia).trim());
            infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);

            Log.e("error", distancia + " data long1 " + infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim() + "-" + parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_INTENTOS().trim()));
            if (distancia > 250) {
                if ((Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_cordenadax().trim()) > 0)
                        && (parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_INTENTOS().trim()) <= 2)
                        && (infoRegistroSalida.gettablaRegistroSalida_CAUSADENOLECTURA().trim().equals(""))) {
                    //  variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim()
                    mensajeT("ESTA CUENTA SE REGISTRO SIN ESTAR UBICADO EN EL PREDIO\nSE RECODIFICARA LA UBICACION \n DEL  PREDIO", msgMedio);
                    return 0;
                }
            }
        } catch (Exception e) {
            mensajeT("No Hay coordenadas iniciales", msgCorto);
            e.printStackTrace();
            return 0;
        }
        return 1;
    }

    private void capturarCoordenadasPredio() {
        if (encenderEstadoActualGPS == 1) {
            if (txtLatitud.getText().toString().trim().equals("0") || txtLatitud.getText().toString().trim().equals("0.00")) {
                txtLatitud.setText(longitudActualGpg.trim().replace(",", "."));
            }

            if (txtLongitud.getText().toString().trim().equals("0") || txtLongitud.getText().toString().trim().equals("0.00"))
                txtLongitud.setText(latitudActualGpg.trim().replace(",", "."));

            if (txtLatitud.getText().toString().trim().length() > 12) {
                txtLatitud.setText(txtLatitud.getText().toString().trim().substring(0, 12));
            }
            if (txtLongitud.getText().toString().trim().length() > 12)
                txtLongitud.setText(txtLongitud.getText().toString().trim().substring(0, 12));
        } else {
            txtLatitud.setText("0.00");
            txtLongitud.setText("0.00");
            numeroDeSatelitesGPS = "0";
            velocidadGPS = "0";
        }
    }

    private void procesarLiquicadionCortado() {
        if (infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim().length() == 0)
            infoRegistroEntrada.settablaRegistroDeEntrada_Factormultipicacion("1");

        variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";procesarLiquicadionCortado ;" + getPhoneDate() + "-" + getPhoneHour();
        escribeResumenTiempo(variableResumenLiquidacion + " " + "procesarLiquicadionCortado: Posicion Actual|" + VariablesGlobales.registroactual);

        if (infoRegistroEntrada.gettablaRegistroDeEntrada_Tipomedida().trim().equals("CT")) {
            // infoClienteSalida.SCLIENTCONSUMO3 =
            // Convert.ToString(variables.EjecutarAjusteUnidades(Double.parseDouble(infoClienteSalida.SCLIENTCONSUMO3)
            // + (variables.consumoactual))).trim();
            infoClienteSalida.settablaClienteSalida_consumo3("" + parseStringToInteger(Double.toString(variables.ejecutarAjusteUnidades(
                    Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO3().trim()) + (variables.consumoactual)))));
            infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
        } else if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R")) {
            infoClienteSalida.settablaClienteSalida_consumo1("" + parseStringToInteger(Double.toString(variables.ejecutarAjusteUnidades(
                    Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) + (variables.consumoactual)))));
            infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger(infoClienteSalida.gettablaClienteSalida_CONSUMO1()));
            infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
        } else {
            infoClienteSalida.settablaClienteSalida_consumo2("" + parseStringToInteger(Double.toString(variables.ejecutarAjusteUnidades(
                    Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) + (variables.consumoactual)))));
            infoRegistroSalida.settablaRegistroSalida_consumotomado("" + parseStringToInteger(
                    Double.toString((variables.consumoactual
                            * Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim())))));
            infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
        }

        if (parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores()) > 1) {
            // mirar las otras opciones de donde tomar los valores a cobrar
            variables.evaluarConServicio(infoMedidorEntrada.gettablaMedidorEntrada_Tipomedidor().trim());
            if (String.format("%1$1s", infoMedidorEntrada.gettablaMedidorEntrada_idcortado().trim()).equals("1")) {
                variables.consumoactual = Double.parseDouble(infoMedidorEntrada.gettablaMedidorEntrada_lecturacorte().trim());
            }

            if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1().trim()) == 0
                    || (Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1().trim()) == 0
                    && Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2().trim()) == 0
                    && Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3().trim()) == 0
                    && Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4().trim()) == 0
                    && Long.parseLong(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5().trim()) == 0)) {
                infoClienteSalida
                        .settablaClienteSalida_valor1("" + parseStringToInteger(
                                Double.toString(
                                        Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1()
                                                .trim())
                                                + (variables.consumoactual
                                                * Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim())))));
            } else {
                if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR2().trim()) == 0
                        || parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Nrodemedidores().trim()) == 2) {
                    if ((Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1().trim()) == 0
                            && Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2().trim()) == 0
                            && Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3().trim()) == 0
                            && Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4().trim()) == 0
                            && Long.parseLong(infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5().trim()) == 0))
                        infoClienteSalida.settablaClienteSalida_valor1("" + parseStringToInteger(Double.toString(Double
                                .parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1().trim()) + (variables.consumoactual * Double
                                .parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim())))));
                    else
                        infoClienteSalida.settablaClienteSalida_valor2("" + parseStringToInteger(Double.toString(
                                (variables.consumoactual
                                        * Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim())))));
                } else
                    infoClienteSalida
                            .settablaClienteSalida_valor3("" + parseStringToInteger(Double
                                    .toString((variables.consumoactual * Double
                                            .parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim())))
                                    .trim()));
            }
        }

        if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) > 0
                && Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) > 0) {
            if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) < Double
                    .parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) / 2)
                infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + (variables.ejecutarAjusteUnidades(Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim())))));
            else
                infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + (variables.ejecutarAjusteUnidades(Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO1().trim()) - ((Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) / 2)) + Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim())))));
        } else if (!infoRegistroEntrada.gettablaRegistroDeEntrada_MARCA().trim().equals("CT"))
            infoClienteSalida.settablaClienteSalida_CONSUMOFACTURADO("" + parseStringToInteger("" + (variables.ejecutarAjusteUnidades(Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMOFACTURADO().trim()) + (variables.consumoactual)))));
    }

    private int evaluarLecturaRegistro(int primero, int N_veces, double l_actual, String
            Estado, String lectura_act, double c_actual) {
        String UltimacuentaTres = "";

        try {
            int tresvecesdiferente = 0;
            int diales, contador_diales;
            double potencia = 0;
            double l_anterior; // con decimales: EBSA la manda con hasta 4
            long promedio, l_cadena;
            String cadena = "";
            int giro_del_registro;
            double diferencia;
            if (variables.nveces <= 0)
                if (infoRegistroSalida.gettablaRegistroSalida_INTENTOS().equals(" "))
                    variables.nveces = 0;
                else
                    variables.nveces = parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_INTENTOS());
            if (variables.nveces >= 9) {
                mensajeT("INTENTO DE LECTURAS LLEGO A SU LIMITE", msgMedio);
                return (0);
            }

            String promedio1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim();// variables.DESENCAPSULAR(infoRegistroEntrada.EREGISTCONSUMOPROMEDIOCLIENTE,
            // variables.CadenaEncapsulada)
            String lecturaAnterior1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim().replace(",", ".");// variables.DESENCAPSULAR(infoRegistroEntrada.EREGISTLECTURAANTERIOR,
            // variables.CadenaEncapsulada);

            if (promedio1.trim().equals(""))
                promedio1 = "       0";

            if (lecturaAnterior1.trim().equals(""))
                lecturaAnterior1 = "       0";

            // Lectura anterior completa, con sus decimales (ver extraerPuntoDecimal): antes se truncaba a entero.
            l_anterior = parseStringToDouble(lecturaAnterior1.trim());
            promedio = Math.round(Double.parseDouble(promedio1.trim().replace(",", "."))) ;/// Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim()));
            if (variables.numdigitos == 0) {
                if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim().equals(""))
                    diales = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos());
                else
                    diales = 5;
            } else {
                diales = variables.numdigitos;
                if (infoRegistroSalida.gettablaRegistroSalida_INFORME().trim().equals(""))
                    infoRegistroSalida.settablaRegistroSalida_informe("CAMBIO DE DIGITOS " + diales);
            }
            if (diales == 0) {
                mensajeT("MAL NUMERO ENTEROS", msgMedio);
                diales = 6;
            }
            reporteEstadoCritica = "";
            potencia = 1;
            contador_diales = diales;
            while (contador_diales > 0) {
                contador_diales--;
                potencia = potencia * 10;
            }
            visualizarInformacionCliente(0);
            if (variables.nveces < 10) {
                if (lectura_act.length() == 0) // la lectura no debe ser cero
                {
                    cadena = "0";// lectura_act;
                } else {
                    if (variables.nveces <  9) {
                        variables.nveces++;
                    }
                    cadena = lectura_act;
                }
                primero = 0;
                // activar un sonido o un lec aun no
                l_cadena = Long.parseLong(cadena);
                variables.lactual = parseStringToDouble(cadena);

                if (infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim().equals("") || infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim().equals("0"))// variables.DESENCAPSULAR(infoRegistroSalida.SREGISTLECTURAMODIFICADA2,
                // variables.CadenaEncapsulada)
                {
                    infoRegistroSalida.settablaRegistroSalida_lecturamodificada1(String.format("%1$10s", cadena.trim()));
                    Log.e("error", "escribe 7");
                    escribirTablasSalida();
                } else {
                    if (infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim().equals("") || infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim().equals("0"))// variables.DESENCAPSULAR(infoRegistroSalida.SREGISTLECTURAMODIFICADA2,
                    // variables.CadenaEncapsulada)
                    {
                        infoRegistroSalida.settablaRegistroSalida_lecturamodificada2(String.format("%1$10s", cadena.trim()));
                        Log.e("error", "escribe 8");
                        escribirTablasSalida();
                    }
                }

                // procurar que el consumo a evaluar sea correcto
                if (variables.lactual < l_anterior) {
                    variables.cactual = potencia + variables.lactual - l_anterior;
                } else {
                    variables.cactual = variables.lactual - l_anterior;
                }
                extraerPuntoDecimal();
                variables.consumoactual = variables.cactual;
                Log.e("error2", "consumo " + variables.consumoactual + "-" + promedio);
                int diferencia2 = 0;
                if (promedio > 0) {
                    Log.e("error2", "consumo " + variables.consumoactual + "-" + promedio);
                    diferencia2 = (int) ((variables.consumoactual * Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim())) - promedio);
                    diferencia2 = (int) (diferencia2 * 100 / promedio);
                } else {
                    diferencia2 = (int) (999999);
                }

                int estadoCritica = 0;

                Log.e("error2", "diferencia2 " + diferencia2);
                if (diferencia2 >= 0 && diferencia2 <= 30) {
                    estadoCritica = 1;
                    variables.impresoraAnalitica = "CONSUMONORMAL N";
                } else if (diferencia2 >= -50 && diferencia2 <= -0.5) {
                    variables.impresoraAnalitica = "CONSUMONORMAL N";
                    estadoCritica = 1;
                } else if (diferencia2 > 31) {
                    variables.impresoraAnalitica = "CONSUMOALTO N";
                    estadoCritica = 2;
                } else {
                    variables.impresoraAnalitica = "CONSUMOBAJO N";
                    estadoCritica = 3;
                }

                ultimaCriticaLectura = "  ";
                if (promedio > 0) {

                    /*parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LI_BNDA_RES().trim()),
                            parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LS_BNDA_RES().trim()),*/

                   /* if (misRangos.abrir_TablaRangos(misRangos.getArchivo_TablaRangos())) {
                        misRangos.setEncontro_TablaRangos(0);
                        misRangos.buscarSecuencial_TablaRangos(("" + diferencia2).trim());// variables.Consumo_actual.ToString().trim());
                        Log.e("error2", "critica 1 " + misRangos.getEncontro_TablaRangos());
                        if (misRangos.getEncontro_TablaRangos() >= 1) {
                            ultimaCriticaLectura = misRangos.gettablaRangos_CODRANGO();
                            estadoCritica = parseStringToInteger(misRangos.gettablaRangos_LEVE().trim());
                        }
                        misRangos.Cerrar_TablaRangos();
                    }*/
                    if(variables.consumoactual > parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LS_BNDA_RES().trim())){
                        estadoCritica = 2;
                    } else if(variables.consumoactual < parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LI_BNDA_RES().trim())){
                        estadoCritica = 3;
                    }else{
                        estadoCritica = 1;
                    }
                } else {
                    //if (Variables.Lactual == l_anterior)
                    //else
                    Log.e("error2", "critica 2 " + variables.consumoactual);
                    if (variables.consumoactual > 2000)
                        estadoCritica = 2;
                    else
                        estadoCritica = 1;
                }

                // Cuenta nueva (LQDA_CSMO = N) de la activa: SIEC cobra promedio si el consumo normalizado llega al tope
                // de 2.000 (EvaluadorDesviacion.cuentaNuevaCobraPromedio). Se trata igual que la desviacion 003 (DV3) de
                // evaluarLecturaAnalitica: misma marca, misma carta y cobro por promedio. Las reactivas llegan con N
                // desde la web y no entran.
                boolean cuentaNuevaPromedio = false;
                if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("A")) {
                    int periodicidadNueva = Math.max(1, parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()));
                    int diasNueva = EvaluadorDesviacion.diasTranscurridos(
                            infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior(), FECHAFACTURADA, periodicidadNueva);
                    double consumoConFactor = Math.round(variables.consumoactual
                            * Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim()));
                    double normalizadoNueva = EvaluadorDesviacion.normalizar(consumoConFactor, diasNueva, periodicidadNueva);
                    if (EvaluadorDesviacion.cuentaNuevaCobraPromedio(infoRegistroEntrada.gettablaRegistroDeEntrada_LQDA_CSMO(), normalizadoNueva)) {
                        cuentaNuevaPromedio = true;
                        estadoCritica = 2;
                        variables.impresoraAnalitica = "CONS. ALTO DV3";
                        infoRegistroSalida.settablaRegistroSalida_comentario2("003");
                        escribirTablasSalida();
                        escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";cuenta nueva;consumo " + formateo(consumoConFactor)
                                + " dias " + diasNueva + " normalizado " + formateo(normalizadoNueva) + " decision PROMEDIO (tope " + EvaluadorDesviacion.TOPE_CUENTA_NUEVA + ")");
                    }
                }

                // procurar que el consumo a evaluar sea correcto
                if (variables.lactual < l_anterior) {
                    // Regla SIEC (ciclo 11: 151 de 153 cuentas): lectura menor a la anterior => 1 mes de promedio.
                    // SIEC no liquida giro de registro.
                    if (indicadorManual == 0 && variables.nveces < 2) {        // el lector confirma una vez
                        variables.lect2 = variables.lactual;
                        mensajeT("LECTURA MENOR A LA ANTERIOR. CONFIRME", msgCorto);
                        marcarCritica(R.drawable.imagen_negativo);
                        return 0;
                    }
                    variables.impresoraAnalitica = "LECT. MENOR P1";
                    variables.estado = "8";
                    // Hasta aqui el consumo es el giro (10^digitos + lectura - anterior). SIEC no lo cobra si no pasa la critica
                    // (respuesta de EBSA del 15-dic, 1.3 y 3.2):
                    //  - reactiva: su critica propia (porcentajes de CRITICA_CONSUMO, que no viajan en el plano) siempre
                    //    rechaza un giro y cobra el promedio; en ciclo 0 mes 10 ninguna de las 6 reactivas con giro se cobro.
                    //  - cuenta nueva en el tope de 2.000: 18 y PRMDIO.
                    // Una cuenta nueva por debajo del tope conserva el giro, como en SIEC.
                    if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().trim().equals("R")) {
                        variables.cactual = Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())
                                * Math.max(1, parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()))
                                / Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim());
                        variables.consumoactual = variables.cactual;
                        escribeResumenTiempo(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";giro de la reactiva;anterior "
                                + formateo(l_anterior) + " lectura " + formateo(variables.lactual) + " se cobra el promedio " + formateo(variables.cactual));
                    } else if (cuentaNuevaPromedio) {
                        variables.cactual = consumoPromedioPorDesviacion();
                        variables.consumoactual = variables.cactual;
                    }
                    variables.lect2 = -1;
                    variables.lect3 = -1;
                    escribirTablasSalida();
                    return 1;
                }

                if (variables.lactual == l_anterior) {
                    if (variables.nveces < 9) {
                        variables.nveces++;
                    }

                    predio_temporal = 1;
                    if ((variables.lect2 == variables.lactual  && variables.nveces >= 2))// ||

                    {
                        reporteEstadoCritica = "LECTURA IGUALES ";
                        variables.estado = "2";
                        Log.e("error", "escribe 9");
                        escribirTablasSalida();

                        // nuevo para solo visualizar el mensaje
                        variables.consumoactual = 0;
                        marcarCritica(android.R.color.transparent);

                        predio_temporal = VariablesGlobales.registroactual;
                        variables.lect2 = -1;
                        variables.lect3 = -1;

                        return (1);
                    } else {
                        marcarCritica(R.drawable.imagen_lecturasiguales);

                        if (variables.lect2 == -1)
                            variables.lect2 = variables.lactual;
                        else {
                            variables.lect3 = variables.lect2;
                            variables.lect2 = variables.lactual;
                        }
                        return (0);
                    }
                }
                giro_del_registro = 0;
                if (variables.lactual < l_anterior) {
                    giro_del_registro = 1;
                    variables.lactual += potencia;
                }
                variables.cactual = variables.lactual - l_anterior;
                extraerPuntoDecimal();
                variables.consumoactual = variables.cactual;
                if (cuentaNuevaPromedio) {
                    // Cobro por promedio, igual que el caso PROMEDIO (003) de evaluarLecturaAnalitica.
                    variables.cactual = consumoPromedioPorDesviacion();
                    variables.consumoactual = variables.cactual;
                }
                int estadosanteriores = 0;

                if (estadoCritica == 1 ) {
                    estadosanteriores = 1;

                    int correcto = 0;

                        correcto = 1;

                    if (correcto == 1) {
                        mensajeT("CONSUMO NORMAL!", msgCorto);
                        if (giro_del_registro != 0)
                            variables.lactual -= potencia;

                        variables.estado = "3";
                        variables.lect2 = -1;
                        variables.lect3 = -1;
                        marcarCritica(android.R.color.transparent);

                        return (1);  // CONSUMO NORMAL
                    }
                } else if (estadoCritica == 3) {
                    variables.estado = "1"; // lectura muy baja
                    if (variables.lect2 == variables.lactual  || (variables.nveces >= 2)) {
                        reporteEstadoCritica = "CONSUMO BAJO";
                        Log.e("error", "escribe 10");
                        escribirTablasSalida();
                        variables.lect2 = -1;
                        variables.lect3 = -1;
                        marcarCritica(android.R.color.transparent);

                        return (1);
                    } else {
                        marcarCritica(R.drawable.imagen_consumobajo);
                    }
                    if (giro_del_registro > 0)
                        variables.lactual -= potencia;
                } else
                // mostrar las desviaciones graves
                {
                    Log.e("error2", "valor desv. grave 2 " + promedio + "-" + variables.consumoactual + "-" + variables.cactual);

                    reporteEstadoCritica = "CONSUMO ALTO";
                    mensajeT("DESV. GRAVE X DEBAJO!", msgCorto);

                    if (estadoCritica == 2) {
                        variables.estado = "7";
                        mensajeT("DESV. MUY GRAVE X ENCIMA!", msgCorto);
                        reporteEstadoCritica = "CONSUMO ALTO";
                    }
                }

                if (estadoCritica == 2) {
                    marcarCritica(R.drawable.imagen_consumoalto);

                    variables.estado = "7";
                } else if (estadoCritica == 3) {                     // Consumo Bajo lectura menor a la anterior
                    marcarCritica(R.drawable.imagen_consumobajo);
                }

                if (variables.lect2 == variables.lactual  && (variables.nveces >= 2)) {
                    if (estadoCritica == 2) {
                        reporteEstadoCritica = "CONSUMO ALTO";
                        Log.e("error", "escribe 11");
                        escribirTablasSalida();
                        marcarCritica(R.drawable.imagen_consumoalto);
                        if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoenergia().equals("R"))
                        {
                            variables.cactual =  (Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())
                                                 * Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()) / Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim()));
                        }
                    }
                    if (giro_del_registro > 0)
                        variables.lactual -= potencia;
                    if (variables.lactual < l_anterior)
                        variables.estado = "8"; // consumo negativo.... posible
                    // fraude

                    variables.lect2 = -1;
                    variables.lect3 = -1;

                    return (1);
                }
                if (lectura_act.length() > 0) {
                    if (variables.nveces >= 2) {
                        notificacion.setSmallIcon(android.R.drawable.stat_sys_warning);
                        notificacion.setContentTitle("Alerta");
                        notificacion.setTicker("Alerta!!!");
                        notificacion.setContentText("* ULTIMO INTENTO *");
                        nm.notify(NOTIF_ALERTA_ID, notificacion.build());
                        mensajeT("* ULTIMOS INTENTOS *", msgCorto);
                    } else if (l_cadena < diales) {
                        mensajeT("REVISE NRO RUEDAS", msgCorto);

                        notificacion.setSmallIcon(android.R.drawable.stat_sys_warning);
                        notificacion.setContentTitle("Alerta");
                        notificacion.setTicker("Alerta!!!");
                        notificacion.setContentText("REVISE NRO RUEDAS");
                        nm.notify(NOTIF_ALERTA_ID, notificacion.build());
                    } else {
                        if (estadosanteriores == 1) {
                            mensajeT("VERIFIQUE  LECTURA POR CONSUMOS ANTERIORES ALTOS", msgLargo);
                        } else {
                            mensajeT("VERIFIQUE  LECTURA", msgCorto);
                        }
                    }
                }
                if (variables.lect2 == -1)
                    variables.lect2 = variables.lactual;
                else
                // if (variables.lect3 == -1)
                {
                    variables.lect3 = variables.lect2;
                    variables.lect2 = variables.lactual;
                }
            } else {
                return (1);
            }
        } catch (Exception e) {
            Log.e("error", "critica " + e.getMessage());
            mensajeT("Problemas en el procedimiento de Critica", msgLargo);
            e.printStackTrace();
        }
        return 0;
    }
    //se modifica esta analitica para maximo dos intentos de lecturas la otra se deja igual
    /**
     * Lo que se cobra cuando la critica manda la lectura a promedio (observacion 18), sin el factor (se multiplica
     * despues). Respuesta de EBSA del 15-dic (1.1 paso 4 y 2.3): SIEC cobra el PRMDIO de lm_suscriptor_dsvccion, que ya
     * es del periodo (promedio de los consumos normalizados a 30 x periodicidad dias); el promedio del REGISTRO es
     * mensual y es el de las causales de promedio (2, 25). Si el PRMDIO no llega se usa, como antes, el promedio del
     * REGISTRO por la periodicidad.
     */
    private double consumoPromedioPorDesviacion() {
        double factor = Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim());
        String prmdio = infoRegistroEntrada.gettablaRegistroDeEntrada_PRMDIO();
        if (prmdio != null && MetasConsumo.esNumero(prmdio)) {
            return MetasConsumo.numero(prmdio) / factor;
        }
        return Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())
                * Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim())
                / factor;
    }

    private int evaluarLecturaAnalitica(int primero, int N_veces, double l_actual, String Estado, String lectura_act, double c_actual) {
        String UltimacuentaTres = "";
        int tresvecesdiferente = 0;
        int diales, contador_diales;
        double potencia = 0;
        double l_anterior; // con decimales: EBSA la manda con hasta 4
        long promedio, l_cadena;
        String cadena = "";
        int giro_del_registro;
        double diferencia;
        try {
            if (variables.nveces <= 0)
                if (infoRegistroSalida.gettablaRegistroSalida_INTENTOS().equals(" "))
                    variables.nveces = 0;
                else
                    variables.nveces = parseStringToInteger(infoRegistroSalida.gettablaRegistroSalida_INTENTOS());
            if (variables.nveces >= 9) {
                mensajeT("INTENTO DE LECTURAS LLEGO A SU LIMITE", msgMedio);
                return (0);
            }

            String promedio1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim();// variables.DESENCAPSULAR(infoRegistroEntrada.EREGISTCONSUMOPROMEDIOCLIENTE,
            // variables.CadenaEncapsulada)
            String lecturaAnterior1 = infoRegistroEntrada.gettablaRegistroDeEntrada_Lecturaanterior().trim().replace(",", ".");// variables.DESENCAPSULAR(infoRegistroEntrada.EREGISTLECTURAANTERIOR,
            // variables.CadenaEncapsulada);

            if (promedio1.trim().equals(""))
                promedio1 = "       0";

            if (lecturaAnterior1.trim().equals(""))
                lecturaAnterior1 = "       0";

            // Lectura anterior completa, con sus decimales (ver extraerPuntoDecimal): antes se truncaba a entero.
            l_anterior = parseStringToDouble(lecturaAnterior1.trim());
            promedio = Long.parseLong(promedio1);
            if (variables.numdigitos == 0) {
                if (!infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos().trim().equals(""))
                    diales = parseStringToInteger(infoRegistroEntrada.gettablaRegistroDeEntrada_Digitos());
                else
                    diales = 5;
            } else {
                diales = variables.numdigitos;
                if (infoRegistroSalida.gettablaRegistroSalida_INFORME().trim().equals(""))
                    infoRegistroSalida.settablaRegistroSalida_informe("CAMBIO DE DIGITOS " + diales);
            }
            if (diales == 0) {
                mensajeT("MAL NUMERO ENTEROS", msgMedio);
                diales = 6;
            }
            reporteEstadoCritica = "";
            potencia = 1;
            contador_diales = diales;
            while (contador_diales > 0) {
                contador_diales--;
                potencia = potencia * 10;
            }
            visualizarInformacionCliente(0);
            if (variables.nveces < 10) {
                if (lectura_act.length() == 0) // la lectura no debe ser cero
                {
                    cadena = "0";// lectura_act;
                } else {
                    if (variables.nveces < 9) {
                        variables.nveces++;
                    }
                    cadena = lectura_act;
                }
                primero = 0;
                // activar un sonido o un lec aun no
                l_cadena = Long.parseLong(cadena);
                variables.lactual = parseStringToDouble(cadena);

                if (infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim().equals("") || infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA1().trim().equals("0"))// variables.DESENCAPSULAR(infoRegistroSalida.SREGISTLECTURAMODIFICADA2,
                // variables.CadenaEncapsulada)
                {
                    infoRegistroSalida.settablaRegistroSalida_lecturamodificada1(String.format("%1$10s", cadena.trim()));
                    Log.e("error", "escribe 7");
                    escribirTablasSalida();
                } else if (infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim().equals("") || infoRegistroSalida.gettablaRegistroSalida_LECTURAMODIFICADA2().trim().equals("0"))// variables.DESENCAPSULAR(infoRegistroSalida.SREGISTLECTURAMODIFICADA2,
                // variables.CadenaEncapsulada)
                {
                    infoRegistroSalida.settablaRegistroSalida_lecturamodificada2(String.format("%1$10s", cadena.trim()));
                    Log.e("error", "escribe 8");
                    escribirTablasSalida();
                }

                // procurar que el consumo a evaluar sea correcto
                if (variables.lactual < l_anterior) {
                    variables.cactual = potencia + variables.lactual - l_anterior;
                } else {
                    variables.cactual = variables.lactual - l_anterior;
                }

                extraerPuntoDecimal();

                variables.consumoactual = variables.cactual;
                Log.e("error2", "consumo " + variables.consumoactual + "-" + promedio);

                // Consumo medido con factor: es el que se factura si la decisión es REAL. Redondeado como SIEC (round, no truncado).
                int diferencia2 = (int) Math.round(variables.consumoactual * Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim()));

                // La desviación se evalúa con el consumo normalizado al período (consumo * 30 * periodicidad / días de calendario
                // entre la lectura anterior y la actual): las bandas de SIEC vienen en la escala del período (1 o 3 meses).
                int periodicidad = Math.max(1, parseStringToInteger(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim()));
                // En liquidación automática los días se cuentan hasta la FECHA_FACTURADA del archivo (p. ej. el
                // corte de octubre), no hasta hoy. En lectura manual FECHAFACTURADA va vacía, así que se usa
                // la fecha del equipo (hoy), igual que antes.
                int diasPeriodo = EvaluadorDesviacion.diasTranscurridos(
                        infoMedidorEntrada.gettablaMedidorEntrada_Fechalectanterior(), FECHAFACTURADA, periodicidad);
                EvaluadorDesviacion.Bandas bandas = new EvaluadorDesviacion.Bandas(
                        infoRegistroEntrada.gettablaRegistroDeEntrada_LQDA_CSMO(),
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LI_BNDA_RES().trim()),
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LS_BNDA_RES().trim()),
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LS_CONS_SUBS().trim()),
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LI_BANDA_ANUAL().trim()),
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LS_BNDA_ANUAL().trim()),
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LI_BDA_TPO_US().trim()),
                        parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LS_BDA_TPO_US().trim()),
                        "1".equals(infoRegistroEntrada.gettablaRegistroDeEntrada_CMBIO_CLSE().trim()),
                        "1".equals(infoRegistroEntrada.gettablaRegistroDeEntrada_CMBIO_NVEL().trim()),
                        "1".equals(infoRegistroEntrada.gettablaRegistroDeEntrada_NRMLZACION().trim()),
                        MetasConsumo.numero(infoRegistroEntrada.gettablaRegistroDeEntrada_PRMDIO())); // vacio = 0
                EvaluadorDesviacion.Resultado evaluacion = EvaluadorDesviacion.evaluar(diferencia2, diasPeriodo, periodicidad, bandas);
                diferencia = evaluacion.consumoNormalizado;
                boolean pendienteInvestigacion = "P".equals(infoRegistroEntrada.gettablaRegistroDeEntrada_LQDA_CSMO().trim());

                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";desviacion ;consumo " + formateo(diferencia2)
                        + " dias " + diasPeriodo + " periodicidad " + periodicidad + " normalizado " + formateo(diferencia) + " decision " + evaluacion.decision;
                escribeResumenTiempo(variableResumenLiquidacion);

                int estadoCritica;
                switch (evaluacion.decision) {
                    case REAL_ESTACIONARIA_O_NUEVA:
                    case REAL_BANDA_RESOLUCION:
                        estadoCritica = 1;
                        variables.impresoraAnalitica = evaluacion.decision == EvaluadorDesviacion.Decision.REAL_BANDA_RESOLUCION
                                ? "CONSUMONORMAL R" : "CONSUMONORMAL E";
                        infoRegistroSalida.settablaRegistroSalida_comentario2(pendienteInvestigacion ? "912" : "000");
                        escribirTablasSalida();
                        break;

                    case REAL_BAJO_BANDA:
                        estadoCritica = 3;
                        infoRegistroSalida.settablaRegistroSalida_comentario2("010");
                        if (diferencia2 > parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LI_BANDA_ANUAL().trim())) {
                            infoRegistroSalida.settablaRegistroSalida_comentario2("011");
                            double lsSubs = parseStringToDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_LS_CONS_SUBS().trim());
                            if (diferencia2 > lsSubs) {
                                infoRegistroSalida.settablaRegistroSalida_comentario2(lsSubs > 0 ? "012" : "013");
                            }
                        }
                        if (pendienteInvestigacion) {
                            infoRegistroSalida.settablaRegistroSalida_comentario2("914");
                        }
                        escribirTablasSalida();
                        variables.impresoraAnalitica = "CONS. BAJOR DV1";
                        break;

                    default: // consumo alto: por encima de la banda de la resolución
                        estadoCritica = 2;
                        switch (evaluacion.decision) {
                            case REAL_SUBSISTENCIA:
                                variables.impresoraAnalitica = "CONS. ALTO DV1";
                                infoRegistroSalida.settablaRegistroSalida_comentario2("001");
                                break;
                            case REAL_CAMBIOS:
                                variables.impresoraAnalitica = "CONS. ALTO DV2";
                                infoRegistroSalida.settablaRegistroSalida_comentario2("002");
                                break;
                            case PROMEDIO:
                                variables.impresoraAnalitica = "CONS. ALTO DV3";
                                infoRegistroSalida.settablaRegistroSalida_comentario2("003");
                                variables.cactual = consumoPromedioPorDesviacion();
                                break;
                            default: // REAL_BANDA_TIPO_USO o REAL_BANDA_ANUAL
                                variables.impresoraAnalitica = "CONS. ALTO Db4";
                                infoRegistroSalida.settablaRegistroSalida_comentario2("005");
                                break;
                        }
                        if (pendienteInvestigacion) {
                            infoRegistroSalida.settablaRegistroSalida_comentario2("913");
                        }
                        escribirTablasSalida();
                        break;
                }

                ultimaCriticaLectura = "  ";
                //este proceso aqui se iria del la seccion
                //creeria que si querevos ver el efecto de invertido asi el consumo sea correcto se retorna para el cobro por promedio
                // procurar que el consumo a evaluar sea correcto

                //fin de lo que primero se quitaria

                if (variables.lactual == l_anterior) {
                    if (variables.nveces < 9) {
                        variables.nveces++;
                    }
                    predio_temporal = 1;
                    if ((variables.lect2 == variables.lactual  && variables.nveces >= 2))// ||
                    {
                        reporteEstadoCritica = "LECTURA IGUALES ";
                        variables.estado = "2";
                        Log.e("error", "escribe 9");
                        variables.impresoraAnalitica = "CONS. CERO DV1";
                        infoRegistroSalida.settablaRegistroSalida_comentario2("001");
                        escribirTablasSalida();

                        // nuevo para solo visualizar el mensaje
                        variables.consumoactual = 0;
                        marcarCritica(android.R.color.transparent);

                        predio_temporal = VariablesGlobales.registroactual;
                        variables.lect2 = -1;
                        variables.lect3 = -1;

                        return (1);
                    } else {
                        marcarCritica(R.drawable.imagen_lecturasiguales);

                        if (variables.lect2 == -1)
                            variables.lect2 = variables.lactual;
                        else {
                            variables.lect2 = variables.lactual;
                        }
                        return (0);
                    }
                }
                giro_del_registro = 0;
                if (variables.lactual < l_anterior) {
                    giro_del_registro = 1;
                    variables.lactual += potencia;
                }
                extraerPuntoDecimal();
                variables.consumoactual = variables.cactual;
                int estadosanteriores = 0;

                if (estadoCritica == 1) {
                    estadosanteriores = 1;

                    int correcto = 0;
                    correcto = 1;

                    if (correcto == 1) {
                        mensajeT("CONSUMO NORMAL!", msgCorto);
                        if (giro_del_registro != 0)
                            variables.lactual -= potencia;
                        variables.estado = "3";
                        variables.lect2 = -1;
                        variables.lect3 = -1;
                        marcarCritica(android.R.color.transparent);

                        return (1);  // CONSUMO NORMAL
                    }
                } else if (estadoCritica == 3) {
                    variables.estado = "1"; // lectura muy baja
                    if ((variables.lect2 == variables.lactual)  || (variables.nveces >= 2)) {//&& variables.lect3 == variables.lactual)
                        reporteEstadoCritica = "CONSUMO BAJO";
                        Log.e("error", "escribe 10");
                        escribirTablasSalida();
                        variables.lect2 = -1;
                        variables.lect3 = -1;

                        marcarCritica(android.R.color.transparent);

                        return (1);
                    } else {
                        if (giro_del_registro != 0)
                            marcarCritica(R.drawable.imagen_negativo);
                        else
                            marcarCritica(R.drawable.imagen_consumobajo);
                    }
                    if (giro_del_registro > 0)
                        variables.lactual -= potencia;
                } else
                // mostrar las desviaciones graves
                {
                    Log.e("error2", "valor desv. grave 2 " + promedio + "-" + variables.consumoactual + "-" + variables.cactual);

                    reporteEstadoCritica = "CONSUMO ALTO";
                    if (giro_del_registro > 0) {
                        mensajeT("DESV. GRAVE X DEBAJO! GIRO MED.", msgCorto);
                        reporteEstadoCritica = "CONSUMO NEGA";
                            marcarCritica(R.drawable.imagen_negativo);
                    }

                    if (estadoCritica == 2 && giro_del_registro == 0) {
                        variables.estado = "7";
                        mensajeT("DESV. MUY GRAVE X ENCIMA!", msgCorto);
                        reporteEstadoCritica = "CONSUMO ALTO";
                    }
                }

                if (estadoCritica == 2) {
                    if (giro_del_registro > 0) {
                        mensajeT("DESV. GRAVE X DEBAJO! GIRO MED.", msgCorto);
                        reporteEstadoCritica = "CONSUMO NEGA";
                        marcarCritica(R.drawable.imagen_negativo);
                        variables.estado = "8";
                    }else {
                        marcarCritica(R.drawable.imagen_consumoalto);
                        variables.estado = "7";
                    }
                } else if (estadoCritica == 3) {                     // Consumo Bajo lectura menor a la anterior

                    marcarCritica(R.drawable.imagen_consumobajo);
                }

                if ((variables.lect2 == variables.lactual ) && (variables.nveces >= 2)) {//&& variables.lect3 == variables.lactual
                    if (estadoCritica == 2) {
                        reporteEstadoCritica = "CONSUMO ALTO";
                        Log.e("error", "escribe 11");
                        escribirTablasSalida();
                        marcarCritica(android.R.color.transparent);
                    }

                    if (giro_del_registro > 0)
                        variables.lactual -= potencia;

                    if (variables.lactual < l_anterior) {
                        reporteEstadoCritica = "CONSUMO NEGA";
                        variables.estado = "8"; // consumo negativo.... posible
                        // fraude
                    }
                    if (infoRegistroEntrada.gettablaRegistroDeEntrada_LQDA_CSMO().equals("P") ||
                            infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("003")) {
                        Log.e("error vamos a cobrar promedio ", "Promedio para cobrar es" + infoRegistroEntrada.gettablaRegistroDeEntrada_promedioNormalizado().trim());
                        //a esto le falta algo ya que teemos otra variacion en observar como se comporta la trimestral
                        //preguntar aqui si aqui se cobra como minimo es un mes del promedio real
                        variables.consumoactual = (Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Consumopromediocliente().trim())
                                * Double.parseDouble(infoClienteEntrada.gettablaEntradaClientes_Bimestral().trim())
                                / Double.parseDouble(infoRegistroEntrada.gettablaRegistroDeEntrada_Factormultipicacion().trim()));// - promedio
                    }
                    variables.lect2 = -1;
                    variables.lect3 = -1;

                    return (1);
                }
                if (lectura_act.length() > 0) {
                    if (variables.nveces >= 3) {
                        notificacion.setSmallIcon(android.R.drawable.stat_sys_warning);
                        notificacion.setContentTitle("Alerta");
                        notificacion.setTicker("Alerta!!!");
                        notificacion.setContentText("* ULTIMO INTENTO *");
                        nm.notify(NOTIF_ALERTA_ID, notificacion.build());
                        mensajeT("* ULTIMOS INTENTOS *", msgCorto);
                    } else if (l_cadena < diales) {
                        mensajeT("REVISE NRO RUEDAS", msgCorto);

                        notificacion.setSmallIcon(android.R.drawable.stat_sys_warning);
                        notificacion.setContentTitle("Alerta");
                        notificacion.setTicker("Alerta!!!");
                        notificacion.setContentText("REVISE NRO RUEDAS");
                        nm.notify(NOTIF_ALERTA_ID, notificacion.build());
                    } else {
                        if (estadosanteriores == 1) {
                            mensajeT("VERIFIQUE  LECTURA POR CONSUMOS ANTERIORES ALTOS", msgLargo);
                        } else {
                            mensajeT("VERIFIQUE  LECTURA", msgCorto);
                        }
                    }
                }
                if (variables.lect2 == -1)
                    variables.lect2 = variables.lactual;
                else
                // if (variables.lect3 == -1)
                {
                    variables.lect2 = variables.lactual;
                }
            } else {
                return (1);
            }
        } catch (Exception e) {
            Log.e("error", "critica " + e.getMessage());
            mensajeT("Problemas en el procedimiento de Critica", msgLargo);
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Deja la diferencia de lecturas (variables.cactual) con 4 decimales, como LECTURA_ANTERIOR de SIEC (NUMBER 14,4).
     * La lectura anterior trae decimales cuando SIEC liquido por promedio un medidor con factor (lectura facturada =
     * anterior + promedio / factor); SIEC liquida round(factor x (lectura - anterior)) sin truncar la diferencia.
     * El redondeo a 4 decimales solo quita el ruido del double (10309 - 10292.3333 = 16.666699999999764).
     * Antes buscaba una coma en el texto del double, que Java siempre escribe con punto: no hacia nada.
     */
    private void extraerPuntoDecimal() {
        variables.cactual = Math.round(variables.cactual * 10000d) / 10000d;
    }

//
//
//
//
//
//
//
//
//
//
//
//
//

    private boolean autorizacion() {
        Date dt = new Date();
        SimpleDateFormat df = new SimpleDateFormat("HHmm");
        String horaPuntual = df.format(dt.getTime());

        // identificar el numero de cuentas a validar antes de las 9:00
        int cuentasleidas = 1;

        if (VariablesGlobales.getActivar_validar_horario().trim().equals("0")) {
            return true;
        }

        if (infoClienteEntrada.gettablaEntradaClientes_Nombre().substring(47, 48).equals("U"))
            cuentasleidas = 10;

        if (VariablesGlobales.totalprediosleidos < cuentasleidas && parseStringToInteger(horaPuntual) > 900) {
            File file = new File(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/LEYOMASDE10.TXT");

            if (file.exists()) {
                return true;
            }
            try {
                SimpleDateFormat df2 = new SimpleDateFormat("yyyyMMdd");
                String fecha = df2.format(dt.getTime());

                File archivoAdmin2 = new File(VariablesGlobales.directorioactual + "/DatosDeEntrada/LECTURAADMINISTRADA.TXT");

                if (!archivoAdmin2.exists()) {
                    mensajeT("No Tiene Autorizacion\n Para trabajar en este Horario... \n Consulte con el Administrador", msgMedio);
                    return false;
                } else {
                    if (archivoAdmin2.exists()) {
                        RandomAccessFile archivoAdmin = new RandomAccessFile(archivoAdmin2, "r");
                        byte[] byteArray;
                        int fileSize = (int) archivoAdmin.length();
                        byteArray = new byte[fileSize];
                        archivoAdmin.readFully(byteArray, 0, fileSize);
                        String datosLeido = new String(byteArray);
                        archivoAdmin.close();

                        if (Double.parseDouble(datosLeido) == Double.parseDouble(fecha))
                            return true;
                        else {
                            mensajeT("Terminal con Autorizacion\n Desactualizada favor... \nAutorizar de nuevo", msgMedio);
                            return false;
                        }
                    }
                }
            } catch (Exception e) {
                mensajeT("Problemas en Validacion de Horario Permitido", msgMedio);
                e.printStackTrace();
            }
        }
        return true;
    }

    /**
     * Funcion que se ejecuta cuando concluye el intent en el que se solicita
     * una imagen ya sea de la c�mara o de la galeria o cuando concluye el
     * intent del BarCode Scanner
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == DialogoInforme.REQUEST_VOZ) { // dictado del informe de la causal
            DialogoInforme.alResultadoVoz(resultCode, data);
            return;
        }
        if (requestCode == TAKE_PICTURE) {//Respuesta Tomar fotos en liq.

            if (resultCode == RESULT_OK) {
                if (data != null) {
                    if (data.hasExtra("output")) {
                        name = data.getParcelableExtra("output");
                    }
                }
                new MediaScannerConnectionClient() {
                    private MediaScannerConnection msc = null;

                    {
                        msc = new MediaScannerConnection(getApplicationContext(), this);
                        msc.connect();
                    }

                    public void onMediaScannerConnected() {
                        msc.scanFile(name, null);
                    }

                    public void onScanCompleted(String path, Uri uri) {
                        msc.disconnect();
                    }
                };
                vecesImagen = 0;
                exitoImagen = 1;
                ejecutarProcesoDeFotoII(vecesImagen);//Ax: idealmente se tomo la foto
            } else {//Ax: No se tomo foto
                Log.e("error", "resul foto nook " + vecesImagen);
                if (vecesImagen > 0) {
                    mensajeT("No se tomo foto, pruebe de nuevo", msgMedio);
                }
                vecesImagen = 1;
                ejecutarProcesoDeFotoII(vecesImagen);
            }
        } else if (requestCode == IntentIntegrator.REQUEST_CODE) {//Respuesta scaner camara

            IntentResult scanResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
            if (buscandoPorBarras) {
                buscandoPorBarras = false;
                String leido = scanResult != null ? scanResult.getContents() : null;
                if (leido != null && !leido.trim().isEmpty()) buscarPorCodigoBarras(leido);
                else mensajeT("No se obtuvo ningun codigo...", msgCorto);
            } else if (scanResult != null) {
                Log.e("error", "request");
                String barcode = null;
                barcode = scanResult.getContents();

                if (validandoMuestra) {
                    validandoMuestra = false;
                    if (barcode != null) verificarBarrasMuestra(barcode);
                    else mostrarDialogoFotoPendiente();
                } else if (barcode != null) {
                    mensajeT("Codigo leido: " + barcode, msgCorto);

                    if (verificaBarras) {//Fue llamado desde XXX   para verificar barras impresas en Rural.
                        verificaBarrasRural(barcode);
                    }
                } else {
                    mensajeT("No se obtuvo ningun codigo...", msgCorto);
                }
            } else {
                mensajeT("No se obtuvo ningun codigo...", msgCorto);
                if (validandoMuestra) {
                    validandoMuestra = false;
                    mostrarDialogoFotoPendiente();
                }
            }
        } else if (requestCode == SCANNER_TECHDATA_REQUEST_CODE) {//Respuesta scaner techdata

            String barcodeMuestra = resultCode == RESULT_OK && data != null ? data.getStringExtra("barcode") : null;
            if (buscandoPorBarras) {
                buscandoPorBarras = false;
                if (barcodeMuestra != null && !barcodeMuestra.trim().isEmpty()) buscarPorCodigoBarras(barcodeMuestra);
                else mensajeT("No se obtuvo ningun codigo...", msgCorto);
            } else if (validandoMuestra) {
                validandoMuestra = false;
                if (barcodeMuestra != null && !barcodeMuestra.trim().isEmpty()) verificarBarrasMuestra(barcodeMuestra);
                else mostrarDialogoFotoPendiente();
            } else if (resultCode == RESULT_OK && data != null) {
                String barcode = data.getStringExtra("barcode");

                if (barcode != null || !barcode.isEmpty()) {
                    mensajeT("Codigo leido: " + barcode, msgCorto);

                    if (verificaBarras) {//Fue llamado desde XXX   para verificar barras impresas en Rural.
                        verificaBarrasRural(barcode);
                    }
                } else {
                    mensajeT("No se obtuvo ningun codigo...", msgCorto);
                }
            } else {
                mensajeT("No se obtuvo ningun codigo...", msgCorto);
            }
        } else if (requestCode == VariablesGlobales.REQUEST_CONNECT_DEVICE) {
            // When DeviceListActivity returns with a device to connect
            if (resultCode == Activity.RESULT_OK) {
                VariablesGlobales.habilitadaimpresora = 1;
                if (EsImpresora521 == 1)
                    pintarImpresora(R.drawable.impresora_ok521);//.impresora_ok);
                else
                    pintarImpresora(R.drawable.impresora_ok420);//.impresora_ok);

                addLog("resultCode==OK");
                // Get the device MAC address
                String address = data.getExtras().getString(DeviceListActivity.EXTRA_DEVICE_ADDRESS);
                String mensajedes = data.getExtras().getString(DeviceListActivity.MENSAJE_DESASOCIAR);
                // Get the BLuetoothDevice object

                if (mensajedes.equals("SI")) {
                    Desasociar();
                } else {
                    BluetoothDevice device = VariablesGlobales.mBluetoothAdapter.getRemoteDevice(address);
                    VariablesGlobales.printerMacAddress = device.getAddress();

                    // Attempt to connect to the device
                    addLog("onActivityResult: connecting device...");
                    connectToDevice(device);
                }
            }
            VariablesGlobales.bDiscoveryStarted = false;
        } else if (requestCode == VariablesGlobales.REQUEST_ENABLE_BT) {
            addLog("requestCode==REQUEST_ENABLE_BT");
            // When the request to enable Bluetooth returns
            if (resultCode == Activity.RESULT_OK) {
                setupComm();
            } else {
                // User did not enable Bluetooth or an error occured
                Toast.makeText(this, R.string.bt_not_enabled_leaving, Toast.LENGTH_SHORT).show();
                finish();
            }
        } else if (requestCode == CAPT_COMENTARIO_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                abrirArchivosDeFacturacion();//Ax refresca los datos actuales que deberia hacer en [CaptCom01] para poder saber si se metio algun codigo de comentario
                infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
                cerrarArchivosFacturacion();
            }
        } else if (requestCode == ANOMALIA_REQUEST_CODE) {
            // Ya no se lanza ModuloDeAnomalias; se conserva por si otra pantalla devolviera este codigo.
            medidorCero = false;
            if (resultCode == RESULT_OK && data != null) {
                aplicarCausaElegida(data.getStringExtra("snumero"));
            }
        } else if (requestCode == BUSQUEDA_REQUEST_CODE) {
            if (resultCode != RESULT_OK || data == null) {
                registrarResultadoBusqueda(false, true); // salio de la busqueda sin escoger
            }
            if (resultCode == RESULT_OK && data != null) {
                try {
                    VariablesGlobales.datodebusqueda = data.getStringExtra("idcliente");

                    VariablesGlobales.tipodebusqueda = Integer.parseInt(data.getStringExtra("opcion"));

                    if (!VariablesGlobales.datodebusqueda.equals("")) // realizar Busqueda
                        buscarCuentaMedidor(VariablesGlobales.datodebusqueda.trim(), 0);
                } catch (Exception ex) {
                    utils.Log(logfile, "[MenuDeLiquidacion]BUSQUEDA_REQUEST_CODE. " + ex.toString());
                }
            }
        } else if (requestCode == ADICIONARNOVDAD_REQUEST_CODE) {//Modulo de Captura de Novedad de Lect

            if (resultCode == RESULT_OK && data != null) {//7855

                try {
                    mensajeNovedad = "";// Ax: anterior: envioHilosNovedades();

                    envioHilos_CertPostal_Censo_Aforos_Novedades(false, true, false, false, false); // Se envian "novedades", "aforos"
                } catch (Exception ex) {
                    utils.Log(logfile, "[MenuDeLiquidacion]ADICIONARNOVDAD_REQUEST_CODE. " + ex.toString());
                }
            }

            VariablesGlobales.opcionmenuseleccion = 0;//**-*
        } else if (requestCode == CONSULTNONVIADS_REQUEST_CODE) {//Modulo de ConsultaNoEnviados

            if (resultCode == RESULT_OK && data != null) {
                try {
                    //esto si vamos a registrar si la foto se tomo o no se tomo
                    abrirArchivosDeFacturacion();
                    if (ConfigSync.modoRest(this)) {
                        SincronizacionService.solicitar(this); // API v1: la cola sale sola; no hace falta probar el SOAP
                    } else {
                        ProbarWS();
                    }
                } catch (Exception ex) {
                    Log.e("error", "no envia " + ex.getMessage());
                    utils.Log(logfile, "[MenuDeLiquidacion]CONSULTNONVIADS_REQUEST_CODE. " + ex.toString());
                }
            }
        } else if (requestCode == SELECCIONDELOTE_REQUEST_CODE) {//Modulo de Seleccion de lote

            if (resultCode == RESULT_OK && data != null) {
                try {
                    if (VariablesGlobales.rangoinicialimpresion > 0 && VariablesGlobales.rangofinalimpresion > 0) {
                        // realizar proceso de impresion en lote
                        abrirArchivosDeFacturacion();

                        MostrarAlertDialog("Imprimir el resumen", "Se imprime el resumen de los clientes ya facturados, del registro "
                                + VariablesGlobales.rangoinicialimpresion + " al " + VariablesGlobales.rangofinalimpresion + ". ¿Continúa?", "ImpresionLote");
                    }
                } catch (Exception ex) {
                    utils.Log(logfile, "[MenuDeLiquidacion]SELECCIONDELOTE_REQUEST_CODE. " + ex.toString());
                }
            }
        } else if (requestCode == ADICINRVERFCION_REQUEST_CODE) {//Modulo de Seleccion de adicion de verificacion (AuditoriaSupervisor)

            if (resultCode == RESULT_OK && data != null) {
                try {
                    if (contadorCuentasGPS_346 == 1800) {//30min
                        contadorCuentasGPS_346 = 600;//30min
                    } else if (contadorCuentasGPS_346 == 600) {//10min
                        contadorCuentasGPS_346 = 1200;//20min
                    } else {
                        contadorCuentasGPS_346 = 30;//30min
                    }
                    contadorCuentasGPS_ctrl = 0;
                    envioHilos_CertPostal_Censo_Aforos_Novedades(false, false, false, true, true);// Ax: Se envia  "censo" + cuentasGPS

                    abrirArchivosDeFacturacion();
                    Log.e("error", "entra en este7");
                    cod_cuentaUlt_foto = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim();
                    mesUlt_foto = infoClienteEntrada.gettablaEntradaClientes_mes().trim();
                    ejecutarProcesoDeFoto(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + "_" + infoClienteEntrada.gettablaEntradaClientes_mes().trim(), 1, tipoFotoDigital, 0, "S", 1);
                    cerrarArchivosFacturacion();
                } catch (Exception ex) {
                    utils.Log(logfile, "[MenuDeLiquidacion]ADICINRVERFCION_REQUEST_CODE. " + ex.toString());
                }
            }
        } else if (requestCode == ADICINCERTIFCAD_REQUEST_CODE) {//documento certificado

            if (resultCode == RESULT_OK && data != null) {
                try {
                    envioHilos_CertPostal_Censo_Aforos_Novedades(false, false, true, false, false);// Se envia  "certificado"
                } catch (Exception ex) {
                    utils.Log(logfile, "[MenuDeLiquidacion]ADICINCERTIFCAD_REQUEST_CODE. " + ex.toString());
                }
            }
        } else if (requestCode == CONFIGFORMATIMP_REQUEST_CODE) {//Configuracion Formato Impresion

            if (resultCode == RESULT_OK && data != null) {
                try {
                    cambiarValoresimpresion();
                } catch (Exception ex) {
                    utils.Log(logfile, "[MenuDeLiquidacion]CONFIGFORMATIMP_REQUEST_CODE. " + ex.toString());
                }
            }
        } else if (requestCode == CHATINSETAR_REQUEST_CODE) {//Chat mesajeria

            banderaChat = true; //Ax: true = leyo msg
        }
        //kimberly nuevo
        else if (requestCode == ALERTACUENTADIRECTA_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                banderaCuentaContratada = 1;
                abrirArchivosDeFacturacion();
                Log.e("error", "entra en activity on 0 " + lecturaT);
                procesarLectura(1, 0, lecturaT, "XY");
                banderaCuentaContratada = 0;
                Log.e("error", "entra en activity on 1");
            }
        } else if (requestCode == CAMBIODIGITOS_REQUEST_CODE) {
            abrirArchivosDeFacturacion();
            infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
            Log.e("INFO", "RESULTE DESPUES DEL CAMBIO DE DIGITOS: " + VariablesGlobales.intcontroltexto);
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";CAMBIO DIGITOS ;" + getPhoneDate() + "-" + getPhoneHour();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Entra a CAMBIO DIGITOS: " + VariablesGlobales.registroactual);

            if (VariablesGlobales.intcontroltexto != 0) {
                variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";CAMBIO DIGITOS ;" + getPhoneDate() + "-" + getPhoneHour();
                escribeResumenTiempo(variableResumenLiquidacion + " " + "CAMBIO DIGITOS: Posicion Actual|" + VariablesGlobales.registroactual);
                infoRegistroSalida.settablaRegistroSalida_informe("CAMBIO DIGITOS:" + VariablesGlobales.intcontroltexto);
                infoRegistroSalida.escribir_TablaRegistroSalida(VariablesGlobales.registroactual);
            }

            infoRegistroSalida.lectura_TablaRegistroSalida(VariablesGlobales.registroactual);
            visualizarInformacionCliente(0);
            cerrarArchivosFacturacion();
        } else if (requestCode == CAMARA_LECTURA_REQUEST_CODE) {
            // ── Retorno de CamaraLecturaActivity (OCR medidor) ─────────────────
            if (resultCode == RESULT_OK && data != null) {
                try {
                    esFotoMedidor = false;
                    yaTomoFotoOcr = true;
                    Log.e("INFO","8 - SETEA EL VALOR DE yaTomoFotoOcr: " + yaTomoFotoOcr);
                    String lecturaOcr = data.getStringExtra(CamaraLecturaActivity.EXTRA_LECTURA_OCR);
                    String fotoPath = data.getStringExtra(CamaraLecturaActivity.EXTRA_NOMBRE_IMAGEN);

                    Log.e("INFO", "CAMARA_LECTURA_REQUEST_CODE | lecturaOcr: " + lecturaOcr
                            + " | foto: " + fotoPath);

                    // Restaurar registro si cambió durante la captura (0 = no se capturo: no se toca)
                    if (capRegistroActual > 0 && capRegistroActual != VariablesGlobales.registroactual) {
                        Log.e("INFO", "CAMARA_LECTURA: registro cambió. Restaurando " +
                                VariablesGlobales.registroactual + " → " + capRegistroActual);
                        VariablesGlobales.registroactual = capRegistroActual;
                        abrirArchivosDeFacturacion();
                        leerInformacionUsuario(1); // leerInformacionUsuario(0) no tenia caso: no recargaba nada
                    }

                    if (fotoPath != null && !fotoPath.trim().isEmpty()) {
                        nombrefoto  = fotoPath.trim();
                        exitoImagen = 1;
                    }
                    vecesImagen = 0;
                    ejecutarProcesoDeFotoII(vecesImagen);
                    alVolverDeCamara(fotoPath != null && new File(fotoPath.trim()).length() > 0);

                    if (lecturaOcr != null && !lecturaOcr.trim().isEmpty()) {
                        lecturaOcrCapturada = lecturaOcr.trim(); // guardar para comparar después
                        final String lecturaFinal = lecturaOcr.trim();
                        runOnUiThread(() -> {
                            txtElectura.setText(lecturaFinal);
                            txtLecturaActualKeyPress(6);
                        });
                    }
                    // Si OCR vacío → operario ingresa manualmente
                    // Si fotoOcrObligatoria=true → txtLecturaActualKeyPress bloqueará ingreso manual
                } catch (Exception ex) {
                    Log.e("ERROR", "[MenuDeLiquidacion]onActivityResult|CAMARA_LECTURA| " + ex.getMessage());
                    utils.Log(logfile, "[MenuDeLiquidacion]onActivityResult|CAMARA_LECTURA| " + ex.getMessage());
                }
            } else {
                esFotoMedidor = false;
                Log.e("INFO", "CAMARA_LECTURA_REQUEST_CODE | RESULT_CANCELED");
                alVolverDeCamara(false);
                // Si es obligatoria NO marcar yaTomoFotoOcr=true → deberá volver a intentar
                if (!fotoOcrObligatoria) {
                    yaTomoFotoOcr = true;
                    Log.e("INFO","9 - SETEA EL VALOR DE yaTomoFotoOcr: " + yaTomoFotoOcr);
                } else {
                    // foto obligatoria y canceló → mostrar diálogo de nuevo
                    androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(this);
                    builder.setTitle("Foto obligatoria");
                    builder.setMessage("La foto del medidor es obligatoria para esta cuenta. Debe tomarla para registrar la lectura.");
                    builder.setCancelable(false);
                    builder.setPositiveButton("Tomar foto", (dialog, which) -> capturaImagenFotografica());
                    builder.setNegativeButton("Ahora no", null);
                    builder.show();
                }
                vecesImagen = 1;
                ejecutarProcesoDeFotoII(vecesImagen);
            }
        } else {
        }
    }

    private void Desasociar() {
        try { //Ax: esta parte trata de cerrar cualquier conexion, pero puede que no exista tal conexion
            ColaImpresion.esperarVacia(3000); // no cortar una factura en curso (< 5 s de ANR)
            VariablesGlobales.btPrintService.stop();
        } catch (Exception ex) {
        }
        utils.WriteLine(logPrint, "");
    }

//
//
//
//
//
//
//
//

    /**
     * Muestra la distancia entre la ultima posicion GPS y el predio de la cuenta en pantalla (verde dentro del
     * rango permitido, rojo fuera). Se llama en cada posicion nueva y al cambiar de cuenta, para que nunca
     * quede la distancia de la cuenta anterior.
     */
    private void actualizarDistanciaPredio() {
        if (txtDistancia == null) return;
        String cx = infoClienteEntrada.gettablaEntradaClientes_cordenadax();
        String cy = infoClienteEntrada.gettablaEntradaClientes_cordenaday();
        cx = cx == null ? "" : cx.trim(); // null si aun no se ha leido ninguna cuenta
        cy = cy == null ? "" : cy.trim();
        boolean predioSinCoordenadas = coordenadaSegura(cx) == 0 || coordenadaSegura(cy) == 0;
        double latActual = coordenadaSegura(VariablesGlobales.coorTempLongitud);
        if (predioSinCoordenadas) {
            txtDistancia.setText("Predio sin coord.");
            txtDistancia.setTextColor(getResources().getColor(R.color.lec_texto2, getTheme()));
            return;
        }
        if ((int) latActual == 0) {
            txtDistancia.setText("Sin GPS");
            txtDistancia.setTextColor(getResources().getColor(R.color.lec_texto2, getTheme()));
            return;
        }
        int distancia = (int) variables.evaluarDistanciaAlPredio(coordenadaSegura(VariablesGlobales.coorTempLongitud),
                coordenadaSegura(VariablesGlobales.coorTempLatitud), coordenadaSegura(cy), coordenadaSegura(cx));
        txtDistancia.setText(distancia + " m del predio");
        txtDistancia.setTextColor(getResources().getColor(distancia <= radioPermitidoMetros() ? R.color.lec_exito : R.color.lec_error, getTheme()));
    }

    public void muestraPosicionActual(Location loc) {
        if (loc == null) {// Si no se encuentra localizacion, se mostrar // "Desconocida"
            txtLongitud.setText("0.0");//antes era "Desconocida"
            txtLatitud.setText("0.0");//antes era "Desconocida"
            velocidadGPS = "0";
        } else {// Si se encuentra, se mostrar� la latitud y longitud
            // Hora del fix, no de llegada: el arbitraje puede volver a mostrar un fix de hace unos segundos.
            long horaFix = loc.getElapsedRealtimeNanos() / 1_000_000L;
            ultimaPosicionRecibidaMs = horaFix > 0 ? horaFix : android.os.SystemClock.elapsedRealtime();
            ultimaPosicionEvento = new Location(loc);
            txtLongitud.setText(String.valueOf(loc.getLatitude()));//Ax: antes txtLatitud
            txtLatitud.setText(String.valueOf(loc.getLongitude()));//Ax: antes txtLongitud
            velocidadGPS = String.valueOf(loc.getSpeed());
            // La ubicacion fusionada no trae extras (getExtras() == null): se conserva el dato del ultimo fix GPS.
            if (loc.getExtras() != null && loc.getExtras().containsKey("satellites")) {
                numeroDeSatelitesGPS = "" + loc.getExtras().getInt("satellites");
            }
            altitudReportadaGPS = String.valueOf(loc.getAltitude());
            fechayHoraReportadaGPS = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(loc.getTime());
            leyoCoordenadas = 1;
            if (LocationManager.GPS_PROVIDER.equals(loc.getProvider())) {
                ultimaPosicionGps = new Location(loc);
            }

            if ((int) loc.getLatitude() != 0) {
                VariablesGlobales.coorTempLongitud = String.valueOf(loc.getLatitude());
            }

            if ((int) loc.getLongitude() != 0) {
                VariablesGlobales.coorTempLatitud = String.valueOf(loc.getLongitude());
            }

            if (VariablesGlobales.coorTempLongitud.length() > 16) {
                VariablesGlobales.coorTempLongitud = VariablesGlobales.coorTempLongitud.substring(0, 15);
            }

            if (VariablesGlobales.coorTempLatitud.length() > 16) {
                VariablesGlobales.coorTempLatitud = VariablesGlobales.coorTempLatitud.substring(0, 15);
            }
            // Distancia al predio de la cuenta en pantalla. Si la cuenta se valido sin GPS (aun no habia
            // posicion), se vuelve a validar ahora que la hay: asi el aviso de "fuera de rango" funciona.
            // Fuera de rango tambien se revalida: si el tecnico se acerco al predio, deja de estarlo.
            if ((estadoUbicacion == UBI_SIN_GPS || estadoUbicacion == UBI_FUERA_RANGO) && (int) loc.getLatitude() != 0) {
                estadoUbicacion = UBI_NO_VALIDADO;
                validarUbicacionContraPredioActual();
            }
            actualizarDistanciaPredio();
        }
    }

    private void generarTextosColillaFactura() {
        String nuevafecha;
        String formatopesos2;
        String comando = "";
        String formato_pesos_3;

        //imprimir aseo
        variables.amd = medidorSalida.gettablaContadorSalida_FECHALECTURA().substring(6, 8) + "/" + medidorSalida.gettablaContadorSalida_FECHALECTURA().substring(4, 6) + "/" + medidorSalida.gettablaContadorSalida_FECHALECTURA().substring(0, 4);
        convertirFormatoDeFecha(variables.amd, fechaanteriorenformato, mesenformato, "D/M/A");
        Log.e("error", "data amd " + variables.amd);
        //nuevo Procedimiento para la presentacion de la fecha de aseo
        comando = "01" + variables.fechahoy.substring(2, variables.fechahoy.length()) + " al ";

        //nuevo para el cambio de la fecha del aseo por lo cual hay que tenerlo del 01 al ultimo dia por ahora el 30

        //se comenta int UltimoDia = (int) variables.calcularNumerodeDias(variables.amd);
        comando = comando + String.format("%1$2s", "30" + "").replace(" ", "0") + variables.fechahoy.substring(2, variables.fechahoy.length());
        //fin procedimiento
        //se clausura eso de abajo y se dejan enviando en blanco
//cambiar para ebsa
        String SubsContri = "         0";
        if (!infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION().trim().equals("0"))
            SubsContri = infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION();
        else
            SubsContri = infoClienteEntrada.gettablaEntradaClientes_MDDOR1SBSDIOCNTRBCION();
//cambiar para ebsa
        comando = "xxx1    " + "                " + "xxx2  " + "\r\n" +
                "xxx3  " + "                " + "xxx 4" + "\r\n" +
                "..." + "\r\n" +
                "...";

        Log.e("error", "colilla1 " + comando);
        escribaTextoDeImpresion(comando);

        if (TieneConcepto51 == 1)
            comando = "  " + alumbrado.substring(1, 13);
        else
            comando = "  " + "           0";

        Log.e("error", alumbrado.length() + " colilla2 " + comando);
        escribaTextoDeImpresion(comando);

        //aqui cambie
        formato_pesos_3 = String.format("%1$10s", formateo(variables.valorconsumo2));
        comando = "     $" + formato_pesos_3;//+"\r\n";
        Log.e("error", "colilla3 " + comando);
        escribaTextoDeImpresion(comando);

        if (variables.tienedeuda == 0) {
            if (MensajeFoes == "") {
                comando = infoClienteEntrada.gettablaEntradaClientes_Informacionadicional().substring(0, 60) + "-";//InfoClienteEntrada.ECLIENTINFORMACIONADICIONAL.Substring(0, 60) + "-";//+"\r\n";
                escribaTextoDeImpresion(comando);
                comando = infoClienteEntrada.gettablaEntradaClientes_Informacionadicional().substring(60, 120);//InfoClienteEntrada.ECLIENTINFORMACIONADICIONAL.Substring(60, 60) + "-";//+"\r\n";
                escribaTextoDeImpresion(comando);
                comando = infoClienteEntrada.gettablaEntradaClientes_Informacionadicional().substring(120, 180);//InfoClienteEntrada.ECLIENTINFORMACIONADICIONAL.Substring(120, 60) + "";//+"\r\n";
            } else {
                comando = MensajeFoes;
                escribaTextoDeImpresion(comando);

                comando = infoClienteEntrada.gettablaEntradaClientes_Informacionadicional().substring(0, 60) + "-";//+"\r\n";
                escribaTextoDeImpresion(comando);
                comando = infoClienteEntrada.gettablaEntradaClientes_Informacionadicional().substring(60, 120) + "-";//+"\r\n";
            }
            if (comando.trim().length() < 30) {
                if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("003"))
                    comando = comando.trim() + " NOTA: Novedad Promediado  SE VISITARA";
                if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().trim().equals("P")) {
                    comando = comando.trim() + " NOTA: Predio Promediado, En Estudio";
                }
                if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("001"))
                    comando = comando.trim() + " NOTA: consumo Alto NO se visitara";
                if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("002"))
                    comando = comando.trim() + " NOTA: Novedad ALTA. NO SE VISITARA ";
                if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("010") ||
                        infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("011") ||
                        infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("010"))
                    comando = comando.trim() + " NOTA: Desviacion Baja NO SE Visita";
            }
            escribaTextoDeImpresion(comando);
        } else {
            if (MensajeFoes == "") {
                comando = "SU CUENTA SE ENCUENTRA EN MORA, CANCELE INMEDIATAMENTE";//+"\r\n";
                escribaTextoDeImpresion(comando);
                comando = "ESTA FACTURA Y EVITE LA SUSPENSION DEL SERVICIO.";//+"\r\n";
                escribaTextoDeImpresion(comando);
                comando = "...";//+"\r\n";

                if (comando.trim().length() < 30) {
                    if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("003"))
                        comando = comando.trim() + " NOTA: Novedad Promediado  SE VISITARA";
                    if (infoRegistroEntrada.gettablaRegistroDeEntrada_tipoDesviacion().trim().equals("P")) {
                        comando = comando.trim() + " NOTA: Predio Promediado, EN Estudio";
                    }
                    if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("001"))
                        comando = comando.trim() + " NOTA: consumo Alto NO se visitara";
                    if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("002"))
                        comando = comando.trim() + " NOTA: Novedad ALTA. NO SE VISITARA ";
                    if (infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("010") ||
                            infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("011") ||
                            infoRegistroSalida.gettablaRegistroSalida_COMENTARIO2().equals("010"))
                        comando = comando.trim() + " NOTA: Desviacion Baja NO SE Visita";
                }
                escribaTextoDeImpresion(comando);
            } else {
                comando = MensajeFoes;
                escribaTextoDeImpresion(comando);
                comando = "SU CUENTA SE ENCUENTRA EN MORA, CANCELE INMEDIATAMENTE";//+"\r\n";
                escribaTextoDeImpresion(comando);
                comando = "ESTA FACTURA Y EVITE LA SUSPENSION DEL SERVICIO.";//+"\r\n";
                escribaTextoDeImpresion(comando);
            }
        }

        comando = infoClienteEntrada.gettablaEntradaClientes_Nombre().substring(0, 40) + " Ced:";//+"\r\n";
        Log.e("error", "colilla16 " + comando);
        escribaTextoDeImpresion(comando);

        variables.amd = fecha_vencimiento.substring(6, 8) + "/" + fecha_vencimiento.substring(4, 6) + "/" + fecha_vencimiento.substring(0, 4);
        convertirFormatoDeFecha(variables.amd, variables.fechahoy, mesenformato, "D/M/A");
        nuevafecha = variables.fechahoy;

        variables.amd = fecha_corte.substring(6, 8) + "/" + fecha_corte.substring(4, 6) + "/" + fecha_corte.substring(0, 4);
        convertirFormatoDeFecha(variables.amd, variables.fechahoy, mesenformato, "D/M/A");

        comando = "Fecha Vence:" + nuevafecha
                + "       Fecha Corte:" + variables.fechahoy;//+"\r\n";

        escribaTextoDeImpresion(comando);

        comando = "41577099980080838020" + String.format("%1$10s", infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim()).replace(" ", "0") + "3900" + String.format("%1$10s", infoClienteSalida.gettablaClienteSalida_VALORFACTURADO().trim()).replace(" ", "0");
        escribaTextoDeImpresion(comando);
        Log.e("error", "colilla19 " + comando);
        escribaTextoDeImpresion(comando);

        comando = "(415)7709998008083(8020)" + String.format("%1$10s", infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim()).replace(" ", "0") + "(3900)" + String.format("%1$10s", infoClienteSalida.gettablaClienteSalida_VALORFACTURADO().trim()).replace(" ", "0");//+"\r\n";
        escribaTextoDeImpresion(comando);

        //este proceso se debe quitar con el tiempo
        variables.amd = infoClienteEntrada.gettablaEntradaClientes_mes();//medidorSalida.gettablaContadorSalida_FECHALECTURA()
        Log.e("error", "colilla20 " + variables.amd);
        if (variables.amd.trim().length() == 0) {
            variables.amd = medidorSalida.gettablaContadorSalida_FECHALECTURA();
        }

        convertirFormatoDeFecha(variables.amd, variables.fechahoy, mesenformato, "AMD");

        if (sumarbloqueenergia < 0) {
            sumarbloqueenergia = sumarbloqueenergia * (-1);
            formatopesos2 = "$" + String.format("%1$12s", "<" + formateo(sumarbloqueenergia) + ">");
        } else {
            formatopesos2 = "$" + String.format("%1$12s", formateo(sumarbloqueenergia) + "");
        }

        comando = variables.mesenformato + "                     " + formatopesos2;//+"\r\n";
        Log.e("error", "colilla21 " + comando);
        escribaTextoDeImpresion(comando);

        if (infoClienteEntrada.gettablaEntradaClientes_Nrofactura().trim().length() < 15)
            comando = infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(0, 5) + "-" + infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(5, 15) + "                     " + aseo;//+"\r\n";
        else
            comando = infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(0, 6) + "-" + infoClienteEntrada.gettablaEntradaClientes_Nrofactura().substring(6, 15) + "                     " + aseo;//+"\r\n";

        Log.e("error", "colilla22 " + comando);
        escribaTextoDeImpresion(comando);

        if (TieneConcepto51 == 1)
            comando = infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "                            " + alumbrado;//+"\r\n";
        else
            comando = infoClienteEntrada.gettablaEntradaClientes_Cuenta() + "                            " + "         0";//+"\r\n";
        Log.e("error", "colilla23 " + comando);
        escribaTextoDeImpresion(comando);

        formatopesos2 = String.format("%1$12s", formateo(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_VALORFACTURADO().trim())));
        comando = "$ " + formatopesos2;//+"\r\n";
        Log.e("error", "colilla24 " + comando);
        escribaTextoDeImpresion(comando);

        //fin proceso nuevo de impresion
        //generacion de los nuevos campos
        //nuevo campo 1 foes
        comando = infoClienteEntrada.gettablaEntradaClientes_consumofoes()+"    " +
                infoClienteEntrada.gettablaEntradaClientes_kwfoes() + "    " +
                infoClienteEntrada.gettablaEntradaClientes_valorfoes() + "    " +
                infoClienteEntrada.gettablaEntradaClientes_facturafoes().trim();//+"\r\n";
        Log.e("error", "colilla25 " + comando);
        escribaTextoDeImpresion(comando);

        //nuevo campo 2 y 3 liquida consumos crear variables
        comando = String.format("%1$-32s", LiquidacionConsumo1.trim()) + "" + LiquidacionConsumo2 + "\r\n" +
                String.format("%1$-32s", LiquidacionConsumo3.trim()) + "" + LiquidacionConsumo4;

        Log.e("error", LiquidacionConsumo1 + " colilla26 " + comando);
        escribaTextoDeImpresion(comando);
        try {
            //imprimir informacion de ASEO nuevos datos
            comando = "**imreime que1//";//String.format("%1$20s", infoClienteEntrada.gettablaEntradaClientes_perioperiodo_facturado().trim());//acomodar en el grafico
            Log.e("error", "colilla27 " + comando);

            comando = "imprime que 2 ";//infoClienteEntrada.getTablaEntradaClientes_CFT() + "       " + infoClienteEntrada.gettablaEntradaClientes_TRLU().replace(".", ",") + "                " + infoClienteEntrada.getTablaEntradaClientes_TAFNA();
            Log.e("error", "colilla28 " + comando);

            comando = "" + "imprime que 3";//infoClienteEntrada.getTablaEntradaClientes_CVNA();//
            Log.e("error", "colilla29 " + comando);

            comando = "" + "imprime que 4";//infoClienteEntrada.getTablaEntradaClientes_VBA();
            Log.e("error", "colilla30 " + comando);

            comando = "imprime que 5";//infoClienteEntrada.getTablaEntradaClientes_TRBL().replace(".", ",");
            Log.e("error", "colilla31 " + comando);

            comando = "imprime que 6";//String.format("%10s", infoClienteEntrada.getTablaEntradaClientes_TRRA().replace(".", ",")) + "                " + SubsContri;//toca mover+"                         "+SubsContri;//sera que aqui va el total del aseo
            Log.e("error", "colilla31 " + comando);
            int sub = 0;
            if (comandoconceptosAseo.length() > 0) {
                sub = comandoconceptosAseo.length() - 2;
            }
            escribaTextoDeImpresion(comandoconceptosAseo.substring(0,sub));

            //nuevos campos
            SeleccionarAcuerdo();

            comando = NroAcuerdo;//"       .......         .......";
            Log.e("error", "colilla32 " + comando);
            escribaTextoDeImpresion(comando);
            comando = " era acuerdo      .....                .....";
            Log.e("error", "colilla33 " + comando);
            escribaTextoDeImpresion(comando);

            comando = " DirAcuerdo salio...";// "  ........";
            Log.e("error", "colilla34 " + comando);
            escribaTextoDeImpresion(comando);

            //cambiar para imprimir solo el valor de aseo//formateo(parseStringToDouble(infoClienteSalida.gettablaClienteSalida_VALORFACTURADO())
//mirar para ebsa
                TotalAseo += 0;//parseStringToDouble(infoClienteEntrada.getTablaEntradaClientes_TRC().replace("-", ""));
            formatopesos2 = String.format("%1$12s", formateo(TotalAseo));
            comando = "  $ " + formatopesos2;//+"\r\n";
            Log.e("error", "colilla35 " + comando);
            escribaTextoDeImpresion(comando);
            Log.e("error", "colilla36 " + comando);
            if (EsImpresora521 == 1)
                escribaTextoDeImpresion(VariablesGlobales.versionApp + " Lect.1" + infoClienteSalida.gettablaClienteSalida_LECTOR().trim() + " Cont.ATI  - ZQ-521");//ersion 24.11.29.A-11 Lect
            else
                escribaTextoDeImpresion(VariablesGlobales.versionApp + " Lect.1" + infoClienteSalida.gettablaClienteSalida_LECTOR().trim() + " Cont.ATI  - RW-420");
        } catch (Exception e) {
            Log.e("error", "colilla " + e.getMessage());
            variableResumenLiquidacion = infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim() + ";ERROR EN COLILLA ;" + e.getMessage().toString();
            escribeResumenTiempo(variableResumenLiquidacion + " " + " Finalizando Colilla: ");
        }
    }

    void GeneracionImpresionEnLote(int RangoInicial, int RangoFinal) {
        int contador = RangoInicial;
        int temporal = variables.clienteactual;

        if (VariablesGlobales.habilitadaimpresora == 0) {
            mensajeT("Alerta De Impresora\n" + "El Proceso de Impresion\n" + "Se encuentra Deshabilitado", msgMedio);
            return;
        }
        try {
            while (contador <= RangoFinal) {
                infoClienteSalida.lectura_TablaClienteSalida(contador);
                if (infoClienteSalida.gettablaClienteSalida_INDFACTURACION().equals("K")) {
                    variables.clienteactual = contador;
                    leerInformacionUsuario(3);
                    if (VariablesGlobales.imprimirSoloPostal == 1) {
                        if (infoClienteEntrada.gettablaEntradaClientes_Facturadomiciliada().trim().equals("P")) {
                            if (generarArchivoTextoImpresion() > 0) {
                                mensajeT("Se generara el TXT del Cliente .." + infoClienteSalida.gettablaClienteSalida_CUENTA(), msgMedio);
                                if (procesoImpresionFactura(0) > 0) {
                                    Log.e("error", "ind fact 3");
                                    infoClienteSalida.settablaClienteSalida_INDFACTURACION("F");
                                    infoClienteSalida.settablaClienteSalida_NROIMPRESIONES("1");
                                    tomarFechaSistema("", "");
                                    infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
                                    infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
                                    infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
                                }
                            }
                        }
                    } else if (generarArchivoTextoImpresion() > 0) {
                        mensajeT("Se generara el TXT del Cliente .." + infoClienteSalida.gettablaClienteSalida_CUENTA(), msgCorto);

                        if (procesoImpresionFactura(0) > 0) {
                            Log.e("error", "ind fact 4");
                            infoClienteSalida.settablaClienteSalida_INDFACTURACION("F");

                            infoClienteSalida.settablaClienteSalida_NROIMPRESIONES("1");
                            tomarFechaSistema(infoClienteSalida.gettablaClienteSalida_FECHAIMPRESION(), infoClienteSalida.gettablaClienteSalida_HORAIMPRESION());
                            infoClienteSalida.settablaClienteSalida_FECHAIMPRESION(variables.amd);
                            infoClienteSalida.settablaClienteSalida_HORAIMPRESION(variables.hm);
                            infoClienteSalida.escribir_TablaClienteSalida(variables.clienteactual);
                        }
                    }
                }
                ++contador;
            }
            mensajeT("Proceso de impresion en Lote Finalizado", msgCorto);
        } catch (Exception ex) {
            mensajeT("Proceso de impresion en lote con Problemas", msgMedio);
            utils.Log(logfile, "[MenuDeLiquidacion]GeneracionImpresionEnLote" + ex.getMessage());
        }
        variables.clienteactual = temporal;
        leerInformacionUsuario(3);
        visualizarInformacionCliente(0);
    }

    public void addLog(String s) {
        if (TAG.length() > 22)
            Log.d(TAG.substring(0, 22), s);
    }

    private void setupComm() {
        // Initialize the array adapter for the conversation thread

        VariablesGlobales.mConversationArrayAdapter = new ArrayAdapter<String>(this, R.layout.activity_txt_remote_device);
        VariablesGlobales.btPrintService = new btPrintFile(this, mHandler);
        if (VariablesGlobales.btPrintService == null) {
            if (TAG.length() > 22) {
                Log.e(TAG.substring(0, 22), "btPrintService init() fail");
            }
        }
    }

    void setConnectState(Integer iState) {
        switch (iState) {
            case btPrintFile.STATE_CONNECTED:
                updateConnectButton(true);
                break;
            case btPrintFile.STATE_DISCONNECTED:
                updateConnectButton(false);
                break;
            case btPrintFile.STATE_CONNECTING:
                addLog("connecting...");
                break;
            case btPrintFile.STATE_LISTEN:
                addLog("listening...");
                break;
            case btPrintFile.STATE_IDLE:
                addLog("state none");
                break;
            default:
                addLog("unknown state var " + iState.toString());
        }
    }

    void updateConnectButton(boolean bConnected) {
        if (bConnected) {
            VariablesGlobales.habilitadaimpresora = 1;

            if (EsImpresora521 == 1)
                pintarImpresora(R.drawable.impresora_ok521);//.impresora_ok);
            else
                pintarImpresora(R.drawable.impresora_ok420);//.impresora_ok);
        } else {
            VariablesGlobales.habilitadaimpresora = 0;
        }
    }

    void connectToDevice(BluetoothDevice _device) {
        if (_device != null) {
            addLog("connecting to " + _device.getAddress());
            VariablesGlobales.btPrintService.connect(_device);

            utils.WriteLine(logPrint, _device.getAddress()); //escribe en log la mac
        } else {
            addLog("unknown remote device!");
        }
    }

//        if (remote.length() == 0)
//
//            // If the MAC address only contains hex digits without the
//            // ":" delimiter, then add ":" to the MAC address string.
//
//
//

    public void doWork() {
        runOnUiThread(new Runnable() {
            public void run() {
                try {
                    if (salirse) return;

                    if (banderaWsOcupado) contocup++;
                    else contocup = 0;

                    if (contocup == 19) {
                        contocup = 0;
                        banderaWsOcupado = false;
                    }

                    contadorCuentasGPS++;

                    if (contadorCuentasGPS == 50) { //300 5min
                        contadorCuentasGPS = 0;
                        verificaSupervisor();
                    }

                    //envio cuentasGPS preguntar
                    contadorEnvioCuentasGPS++;
                    if (contadorEnvioCuentasGPS == 80) {
                        contadorEnvioCuentasGPS = 0;
                        envioHilos_CertPostal_Censo_Aforos_Novedades(false, false, false, false, true); // Se envian "novedades", "aforos"
                    }

//                    //COMENTADO CHAT 0991

                    ImpresoraStatus();
                } catch (Exception e) {
                }
            }
        });
    }

//    /**
//     * ATTENTION: This was auto-generated to implement the App Indexing API.
//     * See https://g.co/AppIndexing/AndroidStudio for more information.
//     */
//        Thing object = new Thing.Builder()
//                .setName("MenuDeLiquidacion Page") // TODO: Define a title for the content shown.
//                // TODO: Make sure this auto-generated URL is correct.
//                .setUrl(Uri.parse("http://[ENTER-YOUR-URL-HERE]"))
//                .build();
//        return new Action.Builder(Action.TYPE_VIEW)
//                .setObject(object)
//                .setActionStatus(Action.STATUS_TYPE_COMPLETED)
//                .build();

    @Override
    public void onStart() {
        super.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Foto exigida y no tomada (se cancelo la camara, se salio de la app o se reinicio el equipo): se vuelve a pedir.
        reanudarFotoPendiente();
        // Mensajes que baja el servicio de sincronizacion: el contador del icono se refresca solo.
        BandejaMensajes.oyente(() -> runOnUiThread(this::actualizarBadgeMensajes));
        actualizarBadgeMensajes();
        if (sacudida != null) sacudida.iniciar();
    }

    @Override
    protected void onPause() {
        BandejaMensajes.oyente(null);
        if (sacudida != null) sacudida.detener(); // fuera de la pantalla (o con la camara abierta) no escucha
        com.gselectroCaqueta.sync.RespaldoSd.ahora(this); // sale de la pantalla: copiar lo último a la SD
        // La linterna no queda encendida fuera de la liquidacion (se apaga tambien al abrir la camara).
        if (!camaraAbierta) apagarLinterna();
        super.onPause();
    }

    @Override
    public void onStop() {
        super.onStop();
    }

    //Ax: recibe el resultado ejecutado de la clase async task del metodo onPostExecute(result).
    public void processFinish(String output) {
    }

    public void ProbarWS() {
        if (banderaWsOcupado) {
            mensajeT("Envios en proceso, espere 1 min.", msgLargo);
            return;
        } //Ax: si hay una conexion abierta no hace nada

        try {
            metodo = "VALIDAR_CONEXION";
            TaskHelper.execute(new AsyncCallWS(), metodo);
            banderaWsOcupado = true;
        } catch (Exception ex) {
            Log.e("error", "probarws " + ex.getMessage());
            mensajeT(ex.getMessage(), msgLargo);
        }
    }

    public boolean getParamsWs() {
        try {
            CrudComunicaciones crudComuni = new CrudComunicaciones(this);
            BDComunicaciones bdc = crudComuni.getParams();
            if (bdc != null) {
                URL = "http://" + bdc.getURL();
                paginaWs = bdc.getPaginaWs();
                RutaAdministrador = bdc.getRutaAdministrador();
                puertoAPI = bdc.getPuertoApi();
                EsComprimido = "1";
                cadenaURLapi = URL.substring(0, URL.lastIndexOf(":") + 1) + puertoAPI + "/api/";

                Log.e("INFO", "RutaAdministrador" + RutaAdministrador);
                return true;
            } else {
                return false;
            }
        } catch (Exception ex) {
            String[] time = getTimeError().split("\\|");
            utils.Log(logfile, "[MenuDeLiquidacion]getParamsWs()|" + ex.getMessage() + "|" + time[0] + "|" + time[1] + "|");
            return false;
        }
    }
    // Ax:  este metodo se debe meter en clase y cambiar por el original. todo
    //Ma: Crea los valores para la impresion de factura Temp, etc...
    private boolean crearvaloresImp() {
        try {
            String nombreArchivo = VariablesGlobales.directorioactual + "/ValoresFormato.log";
            File file = new File(nombreArchivo);

            if (!file.exists()) file.createNewFile();

            String texto = "200\r\n0  \r\n0\r\n0\r\n0\r\n";
            BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(file, true));
            bufferedWriter.write(texto);
            bufferedWriter.close();
            return true;
        } catch (Exception e) {
            Log.e("ERROR", "crearvaloresImp| Error: " + e);
            utils.Log(logfile, "crearvaloresImp| Error: " + e);
        }
        return false;
    }

    //Ax: Lee y carga del archivo "Nombre" si existe
    private boolean cargarArchivoNombre() {
        String linea = "";
        String archivo_nombre = VariablesGlobales.directorioactual + "/DATOSDEENTRADA/NOMBRE";
        File file = new File(archivo_nombre);

        if (!file.exists()) return false;

        try {
            FileReader r = new FileReader(archivo_nombre);
            BufferedReader reader = new BufferedReader(r);

            while ((linea = reader.readLine()) != null) {
                if (linea.trim().equals("")) {
                    continue;
                } else break;
            }

            linea = linea.substring(0, 12).trim();

            Ciclo = linea.substring(0, 4);

            try {
                Municipio = linea.substring(5, 8);
                Seccion = linea.substring(8, 11);
                Division = linea.substring(11, 12);
                return true;
            } catch (Exception e) {
                return false;
            }
        } catch (Exception ex) {
            return false;// "Problema con la carga de:\n Archivo: Ciclo, Municipio...etc."
        }
    }

    private boolean CargarArchivoCarga() {
        String nombreArchivo = VariablesGlobales.directorioactual + "/ArchivosCarga.cfi";
        int contador = 0;
        try {
            FileReader r = new FileReader(nombreArchivo);
            BufferedReader reader = new BufferedReader(r);
            String linea;

            while ((linea = reader.readLine()) != null) {
                if (contador < 1) { // tomar la ruta del sistema administrativo
                    rutaAdministrador = linea.trim();

                    if (!rutaAdministrador.contains(":")) {
                        mensajeT("No hay Archivo de Soporte...\n //ArchivosCarga.cfi", msgLargo);
                        return false;
                    }
                }

                if (contador == 1) { // Ax: sin control de error
                    esComprimido = linea.trim();

                    if (esComprimido.trim().equals("ZIP SI")) {
                        esComprimido = "1";
                    } else {
                        esComprimido = "0";
                    }
                }
                contador++;
            }
            r.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return false;
    }

//    // Captura numero IMEI del telefono
//

    private void mensajeT(String msg, int dur) { //Ax: 1 segundo: 1000

        if (indicadorManual == 0) {
            final Toast toast = Toast.makeText(MenuDeLiquidacion.this, msg, dur);
            toast.setDuration(dur);
            toast.show();

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    toast.cancel();
                }
            }, dur);
        }
    }

    //Ax: muestra mensaje en pantalla con boton 'ok' pero no hace nada
    public void mensajeOk(String msg, final String metodos) {
        if (!pantallaActiva()) {
            Log.w("INFO", "mensajeOk sin pantalla activa: " + msg);
            return;
        }
        if (indicadorManual == 0) {
            androidx.appcompat.app.AlertDialog.Builder builder = DialogosLectura.builder(this);
            builder.setMessage(msg)
                    .setCancelable(false)
                    .setPositiveButton("Entendido", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            switch (metodos) {
                                case "retomaFoto":
                                    capturaImagenFotograficaII();
                                    break;
                            }
                        }
                    });
            androidx.appcompat.app.AlertDialog alert = builder.create();
            alert.show();
        }
    }

    public void ImpresoraStatus() {
        if (VariablesGlobales.habilitadaimpresora < 1) {
            pintarImpresora(R.drawable.impresora_ko);
        }

        switch (VariablesGlobales.btPrintService.getState()) {
            case btPrintFile.STATE_DISCONNECTED:
                pintarImpresora(R.drawable.impresora_ko);
                conn = true;
                break;
            case btPrintFile.STATE_CONNECTED:

                if (EsImpresora521 == 1)
                    pintarImpresora(R.drawable.impresora_ok521);//.impresora_ok);
                else
                    pintarImpresora(R.drawable.impresora_ok420);//.impresora_ok);

                conn = true;
                break;
            case btPrintFile.STATE_CONNECTING:
                if (prt) {
                    prt = false;
                    pintarImpresora(android.R.color.transparent);
                } else {
                    prt = true;
                    if (EsImpresora521 == 1)
                        pintarImpresora(R.drawable.impresora_ok521);//.impresora_ok);
                    else
                        pintarImpresora(R.drawable.impresora_ok420);//.impresora_ok);
                }
                conn = false;
                break;
            case btPrintFile.STATE_IDLE:
                pintarImpresora(R.drawable.impresora_ko);
                conn = true;
                break;
            case btPrintFile.STATE_LISTEN:

                if (EsImpresora521 == 1)
                    pintarImpresora(R.drawable.impresora_ok521);//.impresora_ok);
                else
                    pintarImpresora(R.drawable.impresora_ok420);//.impresora_ok);

                break;
        }
    }

    public void ImpresoraStatusMsg(String msg) {
        switch (VariablesGlobales.btPrintService.getState()) {
            case btPrintFile.STATE_DISCONNECTED:
                mensajeT(msg + "\n Estado: Desconectada", msgCorto);
                break;
            case btPrintFile.STATE_CONNECTED:
                mensajeT(msg + "\n Estado: Conectada", msgCorto);
                break;
            case btPrintFile.STATE_CONNECTING:
                mensajeT(msg + "\n Estado: Conectando...", msgCorto);
                break;
            case btPrintFile.STATE_IDLE:
                mensajeT(msg + "\n Estado: Inactiva", msgCorto);
                break;
            case btPrintFile.STATE_LISTEN:
                mensajeT(msg + "\n Estado: Escuchando", msgCorto);
                break;
        }
    }

    /***
     * Ax: trata de conectar a la impresora, obteniendo la mac guardada en archivo log
     */
    private void conexionForzadaImpresora() {
        String printer = utils.ReadLine(logPrint);

        if (!printer.equals("")) { //Ax: hay algun texto en el log

            try {
                conn = false;
                BluetoothDevice device = VariablesGlobales.mBluetoothAdapter.getRemoteDevice(printer);
                VariablesGlobales.printerMacAddress = device.getAddress();
                connectToDevice(device);
            } catch (Exception ex) {
                conn = true;
                utils.Log(logfile, "[MenuLiquidacion] conexionForzadaImpresora()" + ex.getMessage());
                VariablesGlobales.bDiscoveryStarted = false;
            }
        } else {
            if (VariablesGlobales.btPrintService.getState() == btPrintFile.STATE_DISCONNECTED || VariablesGlobales.btPrintService.getState() == btPrintFile.STATE_IDLE || VariablesGlobales.habilitadaimpresora == 0) {
                conn = true;
            }
            mensajeT("No hay Impresora asociada", msgMedio);
        }
    }

    public void verificaSupervisor() {
        if (indicadorManual == 0) {
            if (contadorCuentasGPS_ctrl == contadorCuentasGPS_346) {
                String msg = "Supervisor Aun en actividad Liquidacion " + contadorCuentasGPS_346 / 60 + " minutos";
                guardarCoordenadas(msg);
            } else {
                guardarCoordenadas("");
            }
        }
    }

//

    public String chatRecibirMensajes(String operario) {
        String respuestaWeb = "";
        if (indicadorManual == 0) {
            WSSoap wsoaps = new WSSoap(URL, paginaWs);

            try {
                respuestaWeb = wsoaps.chatRecibirMensajes("RETORNAR_MENSAJES", operario);
                separador(respuestaWeb);
            } catch (Exception ex) {
                utils.Log(logfile, "[MenuDeLiquidacion]chatRecibirMensajes()" + ex.getMessage());
            }
        }
        return respuestaWeb;
    }

    public void separador(String cadena) {
        File file = new File(CarpetaApp.base(), "/DatosDeSalida/Mensajes.txt");
        String d = "";
        int in = 0;
        cadena = cadena.substring(8, cadena.length());

        for (int i = 0; i < cadena.length(); i++) {
            int c = cadena.indexOf("{", in);
            int cc = cadena.indexOf("}", c);

            if (c == -1 || cc == -1) {
                break;
            } else {
                d += cadena.substring(c + 1, cc) + "0" + "\n";
                Log.e("bien", "sobbreescribe " + d);
                c += 1;
                cc += 1;
                in += c;
            }
        }

        if (file.exists()) {
            try {
                int r = d.indexOf("88888888888", 0);
                if (r == -1) {
                    FileWriter TextOut = new FileWriter(file, true);
                    TextOut.write("\n" + d);
                    TextOut.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            try {
                int r = d.indexOf("88888888888", 0);
                if (r == -1) {
                    OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(file));
                    osw.write(d);
                    osw.flush();
                    osw.close();
                    Log.e("bien", "Los datos fueron grabados correctamente");
                }
            } catch (IOException ioe) {
                Log.e("error", "Los datos no fueron grabados correctamente");
            }
        }
    }

//    // para celular unitech con el laser para leer codigo de barras
//    @Override
//
//
//
//    @Override

    class Reloj3 implements Runnable {
        // @Override
        public void run() {
            while (!myThread.currentThread().isInterrupted()) {
                try {
                    if (indicadorManual == 0) {
                        doWork();
                    }
                    myThread.sleep(3000); // Pause of 1 Second
                } catch (InterruptedException e) {
                    myThread.currentThread().interrupt();
                } catch (Exception e) {
                }
            }
        }
    }

    //Ax: permite llamado asincrono para ejecutar conexion al Ws
    private class AsyncCallWS extends AsyncTask<String, Integer, Void> {
        public String respuesta_ = "";
        ProgressDialog pDialog;
        public String asyncResponse = "";
        public String asynCallFrom = "";

        @Override
        protected Void doInBackground(String... params) {
            asynCallFrom = params[0];

            //nuevo para que el operador de administrativo no envie datos al servidor. La liquidación automática
            // y Cerrar automático son locales: corren para todos (lo que liquidan no se envía si es Administrador o Global).
            boolean local = asynCallFrom.startsWith("liquidacionautomatica") || asynCallFrom.equals("cerrarautomatico");
            if (!local && (TipoOperador.noSincroniza(nivelOperador) || indicadorManual == 1)) { // Administrador y Global
                return null;
            }

            try {
                switch (asynCallFrom) {
                    case "GOGO":
                        IncluirDatosEnModoAutomatico();
                        break;

                    case "comprobarBorradoBackup":
                        comprobarBorradoBackup();
                        break;

                    case "ENVIARFACTURACIONCOLECCION":
                        EnviarFacturacionColeccion();
                        break;

                    case "ENVIOCERTPOSTLCENSOAFORONOVEDADS":
                        respuesta_ = Enviar_CertPostal_Censo_Aforos_Novedades_2();
                        break;

                    case "VALIDAR_CONEXION":
                        WSSoap wsoapp = new WSSoap(URL, paginaWs);
                        respuesta_ = wsoapp.verificarWs(metodo);
                        break;

                    case "ProcesaFotosAsync":
                        asyncResponse = ejecutarProcesoDeFotoIII();
                        break;

                    case "EnviarFotosServer":
                        respuesta_ = EnviarFotosServerAsync();
                        break;

                    case "EnviarLblsServer":
                        respuesta_ = EnviarLblsServerAsync();
                        break;

                    case "tryAll":
                        WSSoap wsoappx = new WSSoap(URL, paginaWs);
                        break;

                    case "ENVIOPOSICIONAMIENTO":
                        envioPosicionamiento();
                        break;

                    case "ValidarNoEnviados":
                        respuesta_ = ValidarNoEnviados();
                        break;
                    case "liquidacionautomatica1":
                        respuesta_ = IncluirDatosEnModoAutomatico(); // del menu
                        break;
                    case "liquidacionautomatica2":
                        respuesta_ = IncluirDatosEnModoAutomatico2(); // del menu
                        break; // faltaba: seguia con IncluirDatosEnModoAutomatico3 (los tres son excluyentes)
                    case "liquidacionautomatica3":
                        respuesta_ = IncluirDatosEnModoAutomatico3(); // del menu
                        break;
                    case "cerrarautomatico":
                        respuesta_ = cerrarCuentasSinLeer(causalCierre);
                        break;

//                    case "AvanzarLecturas":
                }
            } catch (Exception e) {
                respuesta_ = "Error, valide conexion con Ws";
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            super.onPostExecute(result);
            finalizarIndicadorEnvio();
            String msg = "";

            switch (metodo) {
                case "EnviarFotosServer":
                    if (!respuesta_.equals("Proceso de Fotos Exitoso! ✓") || !respuesta_.contains("✓")) {
                        mensajeT("NO SE PUDO ENVIAR FOTOGRAFIAS", msgCorto);
                    }
                    procesandoenvioenHilos_CPCAN = 0;
                    procesandoenvioenHilos = 0;
                    Log.e("error3", "ciclo " + Ciclo.substring(1, 3));
                    if (parseStringToInteger(Ciclo.substring(1, 3)) == 0 || parseStringToInteger(Ciclo.substring(1, 3)) == 24 || parseStringToInteger(Ciclo.substring(1, 3)) == 1 || parseStringToInteger(Ciclo.substring(1, 3)) == 25
                            || parseStringToInteger(Ciclo.substring(1, 3)) == 6 || parseStringToInteger(Ciclo.substring(1, 3)) == 23 || parseStringToInteger(Ciclo.substring(1, 3)) == 10 || parseStringToInteger(Ciclo.substring(1, 3)) == 11
                            || parseStringToInteger(Ciclo.substring(1, 3)) == 30 || parseStringToInteger(Ciclo.substring(1, 3)) == 31 || parseStringToInteger(Ciclo.substring(1, 3)) == 32 || parseStringToInteger(Ciclo.substring(1, 3)) == 57) {
                        enviarLbls();
                    }
                    break;

                case "EnviarLblsServer":
                    procesandoenvioenHilos_CPCAN = 0;
                    procesandoenvioenHilos = 0;
                    envioFacturacionHilos();
                    break;

                case "tryAll":
                    banderaWsOcupado = false;
                    break;

                case "ENVIOCERTPOSTLCENSOAFORONOVEDADS":
                    Log.e("error", "entra a cambiar valor");
                    procesandoenvioenHilos_CPCAN = 0;
                    procesandoenvioenHilos_chat = false;
                    if (respuesta_.equals("ok")) {
                        EnviarFotos();
                        pintarRed(R.drawable.redactiva);
                        Enviar_CertPostal_Censo_Aforos_Novedades_3();
                    } else {
                        if (respuesta_.length() > 30) {
                            mensajeT("No hubo envio " + ";\n " + respuesta_.substring(0, 30), msgCorto);
                        } else {
                            mensajeT("No hubo envio " + ";\n " + respuesta_, msgCorto);
                        }
                    }
                    break;

                case "ProcesaFotosAsync":
                    if (!asyncResponse.contains("✓") && asyncResponse.contains("|")) {
                        utils.Log(logfile, "[MenuDeLiquidacion]ProcesaFotosAsync(POS): " + asyncResponse);
                        String[] mss = asyncResponse.split("\\|");
                        VariablesGlobales.tipodebusqueda = 6;
                        VariablesGlobales.datodebusqueda = capRegistroActual + "";
                        Log.e("INFO", "mss length: " + mss.length);
                        if (mss.length > 1) {
                            if (!mss[1].trim().equals("") && mss[2].trim().equals("Problema Grabando Nombre de Foto")) {
                                if (mss[1].trim().equals(infoClienteEntrada.gettablaEntradaClientes_Cuenta().trim())) {
                                    exigirFotoCuentaActual("foto no grabada, repetir");
                                }
                                mensajeOk("DEBE TOMAR FOTO DE NUEVO\n\n" + "Verifique Datos de la Cuenta: " + mss[1], "retomaFoto");
                            }
                        }
                    } else {
                        EnviarFotos();//* EnviarFotografias();
                    }
                    break;

                case "VALIDAR_CONEXION":
                    try {
                        Integer.parseInt(respuesta_);//genera excepcion si diferente de 1

                        pintarRed(R.drawable.redactiva);
                        MostrarAlertDialog("Envío al servidor", "La conexión está bien. ¿Activa el envío de las lecturas al servidor?", "validarconexion");
                    } catch (NumberFormatException e) {
                        pintarRed(R.drawable.redinativa);
                        mensajeT("NO HAY CONEXION\n CON EL SERVIDOR...\n SE INACTIVO EL\n ENVIO AUTOMATICO", msgCorto);
                        conexionGPRSActiva = 0;
                        cerrarArchivosFacturacion();
                    } catch (Exception e) {
                    }
                    procesandoenvioenHilos = 0;
                    banderaWsOcupado = false;
                    break;
                case "ValidarNoEnviados":
                    cerrarDialogoCarga();
                    ValidandoNoEnv = 0;
                    Log.e("INFO", "ValidarNoEnviados| respuesta_:" + respuesta_);
                    Log.e("INFO", "ValidarNoEnviados| CuentasProblema:" + CuentasProblema);

                    // Siempre (tambien si fallo a medias): la pantalla vuelve a la cuenta en curso, leida de nuevo.
                    abrirArchivosDeFacturacion();
                    leerInformacionUsuario(1);
                    visualizarInformacionCliente(0);
                    cerrarArchivosFacturacion();
                    if (respuesta_.contains("VALIDACION REALIZADA") || respuesta_.equals("VALIDACION REALIZADA")) {
                        if (!CuentasProblema.trim().equals("")) {
                            mensajeT("Cuentas Problema:\n" + CuentasProblema, msgLargo);
                        }

                        // El reenvio lee CO_COBRO.SDA directamente; ya no hace falta la copia CO_COBROHILOS.SDA.
                        Log.e("INFO", "PROCESO CONCLUIDO CON:\n" + "No Leidas: " + Noleidas + "\n" + "Recuperadas para Enviar: " + LeidasNoenviadas);
                        mensajeOk("PROCESO CONCLUIDO CON:\n" + "No Leidas: " + Noleidas + "\n" + "Recuperadas para Enviar: " + LeidasNoenviadas, "");
                    } else {
                        mensajeOk(respuesta_, "");
                    }
                    break;
                case "cerrarautomatico":
                    cerrarDialogoCarga();
                    indicadorManual = 0;
                    mensajeOk(respuesta_.contains("|") ? respuesta_.substring(respuesta_.indexOf('|') + 1) : respuesta_, "");
                    break;
                case "liquidacionautomatica1":
                case "liquidacionautomatica2":
                case "liquidacionautomatica3":
                    cerrarDialogoCarga();
                    indicadorManual = 0;
                    String[] resp = {};
                    if (respuesta_.contains("|") && respuesta_.length() > 0) {
                        if (respuesta_.contains("INFO") || respuesta_.contains("ERROR")) {
                            resp = respuesta_.split("|");
                            mensajeT(resp[1], msgLargo);
                        }
                    } else {
                        mensajeT("Error al liquidar automaticamente comuniquese con el supervisor", msgLargo);
                    }
                    break;
//                case "AvanzarLecturas":
//
//
//                            case "OK":
//                            case "ERROR":
            }

            if (!msg.isEmpty()) {
                mensajeT(msg, msgLargo);
            }
            respuesta_ = "";
        }

        @Override
        protected void onPreExecute() {
            iniciarIndicadorEnvio();
        }

        @Override
        protected void onCancelled() {
            finalizarIndicadorEnvio();
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
        }
    }

    private class UsarGPS implements LocationListener {
        @Override
        public void onLocationChanged(Location loc) {
            if (loc != null) ultimaPosicionGps = new Location(loc); // ControlEntornoTerminal compara el reloj con este
            recibirPosicion(loc);
        }

        @Override
        public void onProviderDisabled(String provider) {
            // Antes no se actualizaba: el estado del GPS solo se leia al abrir la pantalla.
            if (LocationManager.GPS_PROVIDER.equals(provider)) {
                encenderEstadoActualGPS = 0;
                ultimaPosicionGps = null;
            }
        }

        @Override
        public void onProviderEnabled(String provider) {
            if (LocationManager.GPS_PROVIDER.equals(provider)) {
                encenderEstadoActualGPS = 1;
                estadoUbicacion = UBI_NO_VALIDADO;
            }
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {
        }
    }

    private class AsyncCallChat extends AsyncTask<String, Integer, Void> {
        public String respuesta_;

        @Override
        protected Void doInBackground(String... params) {
            try {
                switch (metodo) {
                    case "CHATRECIBE":
                        if (isCancelled()) break;
                        UtilsNet utilnet = new UtilsNet();
                        boolean hayI = utilnet.hayInternet(getApplicationContext());
                        if (!hayI) {
                            respuesta_ = "SINCONEXION";
                        } else {
                            respuesta_ = chatRecibirMensajes(lector);
                        }
                        break;
                }
            } catch (Exception e) {
                respuesta_ = "Error, valide conexion con Ws";
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            super.onPostExecute(result);

            switch (metodo) {
                case "CHATRECIBE":
                    procesandoenvioenHilos_chat = false;
                    if (respuesta_.equals("SINCONEXION")) {
                        pintarRed(R.drawable.redinativa);
                        break;
                    } else {
                    }

                    if (respuesta_.contains("No tiene Mensajes para leer")) {
                        pintarRed(R.drawable.redactiva);
                        if (banderaChat) {
                        }
                    } else {
                        if (!banderaChat) {
                        }
                        pintarRed(R.drawable.redactiva); //-1 si hay msg
                    }
                    break;
            }
        }

        @Override
        protected void onPreExecute() {
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
        }
    }

    //nuevo metodo para leer el archivo ValoresFormato
    //y mover los graficos
    public void leerArchivoFormato() {
        try {
            String Valortexto2 = "";
            String ArchivoFormato = VariablesGlobales.getDirectorioactual() + "/ValoresFormato.log";
            File file = new File(ArchivoFormato);

            if (file.exists()) {
                FileReader r = new FileReader(file);
                BufferedReader reader = new BufferedReader(r);
                String linea = "";
                int cont = 0;

                while ((linea = reader.readLine()) != null) {
                    cont++;
                    if (cont == 2) {
                        Valortexto2 = linea.trim();
                    }
                }
                r.close();
            }
            moverGrafico = Integer.parseInt(Valortexto2);
        } catch (Exception e) {
        }
    }

    public void lecturaActual() {
        if (indicadorManual == 0)
            txtElectura.setText("");
//               avanza
        abrirArchivosDeFacturacion();
        avanzarRegistro();
        visualizarInformacionCliente(0);
        cerrarArchivosFacturacion();
        variables.impresora = "   ";
    }

    public void tryAll() {
        if (tryAlL) return;

        if (banderaWsOcupado) return; //Ax: si hay una conexion abierta no hace nada

        try {
            metodo = "tryAll";
            TaskHelper.execute(new AsyncCallWS(), metodo);
            banderaWsOcupado = true;
        } catch (Exception ex) {
            utils.Log(logfile, "tryAll" + ex.getMessage());
            banderaWsOcupado = false;
        }
    }

    private void tryAll(String rest) {
        banderaWsOcupado = false;
        Printzpl xmlrest = new Printzpl(serialPDA);
        try {
            if (rest.length() < 120) {
                if (xmlrest.isSerialPDA()) {
                    return;
                }
            }

            String gs = xmlrest.printerZpl(rest);

            if (gs.length() > 150) {
                gs = gs.substring(136, 146);
            }

            if (xmlrest.mPrint(gs) || !xmlrest.isSerialPDA()) {
                Intent intent = new Intent(getApplicationContext(), MenuDeLiquidacion.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("L", true);
                startActivity(intent);
                this.finish();
            } else {
                tryAlL = true;
            }
        } catch (Exception ex) {
            utils.Log(logfile, "tryAll" + ex.getMessage() + xmlrest.borrar + "...__");
            banderaWsOcupado = false;
        }
    }

    // Suma los dias recibidos a la fecha
    public Date sumarRestarDiasFecha(Date fecha, int dias) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(fecha); // Configuramos la fecha que se recibe
        calendar.add(Calendar.DAY_OF_YEAR, dias); // numero de dias a anniadir, o
        // restar en caso de dias<0
        return calendar.getTime(); // Devuelve el objeto Date con los nuevos
        // dias annadidos
    }

    private boolean abrirFestivos(String fechavence) {
        misFestivos.setArchivo_TablaFestivos(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/FESTIVOS.TXT");
        File file = new File(misFestivos.getArchivo_TablaFestivos());

        if (file.exists() && file.length() > 0) {
            if (misFestivos.abrir_TablaFestivos(misFestivos.getArchivo_TablaFestivos())) {
                misFestivos.buscarbinario_TablaFestivos(fechavence);
                Log.e("error", "encontro fes " + misFestivos.getEncontro_TablaFestivos());
                if (misFestivos.getEncontro_TablaFestivos() > 0) {
                    misFestivos.Cerrar_TablaFestivos();

                    return true;
                }
                misFestivos.Cerrar_TablaFestivos();
            }
        }
        return false;
    }

    private void SeleccionarAcuerdo() {
        String CadenaTomada = "";

        String ArchivoAcuerdos = VariablesGlobales.directorioactual + "/DATOSDEENTRADA/acuerdos.txt";
        Log.e("error", "entra a acuerdos0 ");

        try {
            File file = new File(ArchivoAcuerdos);

            if (file.exists()) {
                abrirArchivosDeFacturacion();
                FileReader leerImp = new FileReader(ArchivoAcuerdos);
                BufferedReader reader = new BufferedReader(leerImp);

                int cont = 0;
                CadenaTomada = "";
                int contador = 0;
                char[] r = {'|'};
                Log.e("error", "entra a acuerdos ");
                while ((CadenaTomada = reader.readLine()) != null) {
                    contador++;
                    Log.e("error", "entra a acuerdos1 " + CadenaTomada.replace("|", ";").split(";"));
                    CadenaTomada = CadenaTomada.replace("|", ";");
                    String[] arr = CadenaTomada.split(";");
                    int contadordepartes = arr.length;
                    for (int i = 0; i < contadordepartes; i++) {
                        if (i == 0)
                            MunAcuerdo = arr[i];
                        else if (i == 1)
                            NroAcuerdo = arr[i];
                        else if (i == 2)
                            DirAcuerdo = arr[i];
                        else if (i == 3)
                            TelAcuerdo = arr[i];
                        else
                            i = 100;
                    }
                    if (Integer.parseInt(String.format("%1$3s", MunAcuerdo.trim()).replace(" ", "0")) == Integer.parseInt(String.format("%1$3s", infoClienteEntrada.gettablaEntradaClientes_Municipio().trim()).replace(" ", "0"))) {
                        break;
                    } else {
                        MunAcuerdo = "";
                        NroAcuerdo = "";
                        DirAcuerdo = "";
                        TelAcuerdo = "";
                    }
                }

                reader.close();
            }
        } catch (IOException e) {
            Log.e("error", "archivo acuerdos " + e.getMessage());
        } catch (Exception e) {
            Log.e("error", "archivo acuerdos e " + e.getMessage());
        }
    }

    private void consumos_historicos() {
        String consumo = "";
        String comando;
        int i, numlineas = 6, potencial = 10; //, mes=0
        int tope_grafica_consumo = 810;// + moverGrafico;
        String MesesFacturados;
        double consmax = 0;
        int X, pot = 0;
        double valorincremento = 0;

        //talvez InfoRegistroSalida.SREGISTFECHALECTURA = Variables.Amd.Substring(6, 4) + Variables.Amd.Substring(3, 2) + Variables.Amd.Substring(0, 2);

        anosperiodos = "";
        mesesperiodos = "";
        consumosperiodos = "";

        mesesperiodos = infoRegistroEntrada.gettablaRegistroDeEntrada_periodo6().trim() + "     ";
        mesesperiodos += infoRegistroEntrada.gettablaRegistroDeEntrada_periodo5().trim() + "     ";
        mesesperiodos += infoRegistroEntrada.gettablaRegistroDeEntrada_periodo4().trim() + "     ";
        mesesperiodos += infoRegistroEntrada.gettablaRegistroDeEntrada_periodo3().trim() + "     ";
        mesesperiodos += infoRegistroEntrada.gettablaRegistroDeEntrada_periodo2().trim() + "     ";
        mesesperiodos += infoRegistroEntrada.gettablaRegistroDeEntrada_periodo1().trim() + "     ";
        mesesperiodos += infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().substring(4, 6) + "   ";

        anosperiodos = "-" + infoRegistroEntrada.gettablaRegistroDeEntrada_ano6() + "     -" + infoRegistroEntrada.gettablaRegistroDeEntrada_ano5() + "  " +
                "   -" + infoRegistroEntrada.gettablaRegistroDeEntrada_ano4() + "     -" + infoRegistroEntrada.gettablaRegistroDeEntrada_ano3() + "  " +
                "   -" + infoRegistroEntrada.gettablaRegistroDeEntrada_ano2() + "     -" + infoRegistroEntrada.gettablaRegistroDeEntrada_ano1() + "  " +
                "   -" + infoRegistroSalida.gettablaRegistroSalida_FECHALECTURA().substring(2, 4);

        consumosperiodos = infoRegistroEntrada.gettablaRegistroDeEntrada_consumo6() + "   " + infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5() +
                "   " + infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4() + "   " + infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3() +
                "   " + infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2() + "   " + infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1() + "   ";
        //InfoClienteSalida.SCLIENTCONSUMO2 cambiar por este valor la resentacion de la factura

        // alerta el porque se refleja este campo como el valor real liquidado
        // infoClienteSalida.SCLIENTCONSUMO2
        double consumoFacturado = Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim());

        if (consumoFacturado < 99999) {
            if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1().trim()) > 0 && (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1().trim()) != Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2())))
                consumosperiodos = consumosperiodos + String.format("%1$5s", (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) + Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1().trim()))) + " Kwh";
            else
                consumosperiodos = consumosperiodos + String.format("%1$5s", infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim().replace(".", ",")) + " Kwh";
        } else {
            consumosperiodos = consumosperiodos + "99999  Kwh";
        }

        consumo = infoRegistroEntrada.gettablaRegistroDeEntrada_consumo6() + infoRegistroEntrada.gettablaRegistroDeEntrada_consumo5() +
                infoRegistroEntrada.gettablaRegistroDeEntrada_consumo4() + infoRegistroEntrada.gettablaRegistroDeEntrada_consumo3() +
                infoRegistroEntrada.gettablaRegistroDeEntrada_consumo2() + infoRegistroEntrada.gettablaRegistroDeEntrada_consumo1();
        //InfoClienteSalida.SCLIENTCONSUMO2 cambiar por este valor la resentacion de la factura

        // alerta el porque se refleja este campo como el valor real liquidado
        // infoClienteSalida.SCLIENTCONSUMO2

        if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) < 99999) {
            if (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1().trim()) > 0 && (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1().trim()) != Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2())))
                consumo = consumo + String.format("%1$5s", (Double.parseDouble(infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim()) + Double.parseDouble(infoClienteSalida.gettablaClienteSalida_VALOR1().trim()))) + " Kwh";
            else
                consumo = consumo + String.format("%1$5s", infoClienteSalida.gettablaClienteSalida_CONSUMO2().trim().replace(".", ",")) + " Kwh";
        } else {
            consumo = consumo + "99999";
        }

        Log.e("error", consumo + " texto consumo ");
        for (i = 0; i <= 6; i++) {
            int y = i * 5;
            if (Double.parseDouble(consumo.substring(y, (y + 5))) > consmax)
                consmax = Double.parseDouble(consumo.substring(y, (y + 5)).trim());
        }

        if (consmax >= 100)
            potencial = 100;
        for (i = 1; pot < consmax; i++)
            pot = potencial * i;

        if (pot == 0)
            pot = 1;

//antes i = 0; i <= numlineas - 1; i++
        for (i = 0; i <= numlineas; i++) {
            X = (int) (tope_grafica_consumo - (Double.parseDouble(consumo.substring(i * 5, i * 5 + 5)) * 45) / pot);
            comando = (40 + (65 * i)) + " " + X + " " + (40 + (65 * i)) + " " + tope_grafica_consumo + " 15";
            escribaTextoDeImpresion(comando);
        }
        while (i++ <= numlineas)
            escribirLineaEnBlanco(1);
    }

    public void tomoLectura() {
        if (indicadorManual == 0) {
            File archivoT = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/TOMOLECTURA.TXT");

            if (archivoT.exists()) {
                archivoT.delete();
            }

            try {
                RandomAccessFile rFile = new RandomAccessFile(archivoT, "rw");
                rFile.writeBytes(variables.totalregistrosleidos + "|" + variables.totalcausasnolectura + "|");
                rFile.close();
            } catch (IOException ioe) {
                try {
                    if (archivoT.exists())
                        archivoT.delete();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void envioPosicionamiento() {
        // Bloque E: en modo API el seguimiento va por tracking/ubicaciones (el POSICIONAMIENTO del SOAP no guarda nada).
        if (ConfigSync.modoRest(this)) return;
        if (indicadorManual == 0) {
            SoapArrays soapA = new SoapArrays();
            soapA.execute("enviarP", getApplicationContext(), URL, paginaWs, "POSICIONAMIENTO", serialPDA, arma_cuentasGps[4], fechayHoraReportadaGPS.trim(), VariablesGlobales.coorTempLatitud, VariablesGlobales.coorTempLongitud, numeroDeSatelitesGPS.trim(), fechaSatelite, lector, "", acentsCic(Ciclo), (Municipio + Seccion + Division));
        }
    }

    private String acentsCic(String mns) {
        mns = mns.replace("O", "").replace("N", "").replace("D", "");
        return mns;
    }

    /** Una sola instancia por proceso: el hilo y el archivo abierto sobreviven a recrear la Activity. */
    private static final com.gsutil.BitacoraAsincrona bitacoraTiempos = new com.gsutil.BitacoraAsincrona("bitacora-tiempos");

    /**
     * Linea en DATOSDESALIDA/RESUMENTIEMPO.SDA con marca "yyyy-MM-dd HH:mm:ss.SSS|" (antes sin hora y
     * abriendo/cerrando el archivo en el hilo UI ~50 veces por factura). Seguro desde cualquier hilo.
     */
    private void escribeResumenTiempo(String texto) {
        bitacoraTiempos.escribir(new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/RESUMENTIEMPO.SDA"), texto);
    }

    public void enviarLbls() {
        if (ConfigSync.modoRest(this)) { // API v1: los LBL van por la cola (encolarArchivoRest)
            SincronizacionService.solicitar(this);
            return;
        }
        try {
            Log.e("error3", "intenta enviar ");
            String respuesta;
            int cantLbls = 20;
            RutaZip = VariablesGlobales.directorioactual + "/LBLS/" + "LBLS" + Municipio + Seccion + Division + ".ZIP";
            List<String> lbls = new ArrayList<String>(); //Ax: Contendra lista de solo  archivos JPG
            int desde = 51;
            int hasta = 52;

            FileReader r = new FileReader(VariablesGlobales.directorioactual + "/LBLS/" + "L" + Ciclo + Municipio + Seccion + Division); //Ax: se recorre el archivo para capturar las no eviadas o en envio
            BufferedReader reader = new BufferedReader(r);
            String linea;
            int conteo = 0;
            int conteoPos = 0;
            posicLblCont = new int[cantLbls + 1];//Ax: va a guardar la posicion real de la linea
            String Ultimafoto = "";
            while ((linea = reader.readLine()) != null) {
                conteo++;
                if (linea.substring(desde, hasta).equals("X") || linea.substring(desde, hasta).equals("_")) {
                    File fotop = new File(VariablesGlobales.directorioactual + "/LBLS/" + linea.substring(0, 50).trim());

                    if (fotop.exists() && !fotop.isDirectory()) {
                        conteoPos++;
                        if (conteoPos == 20) {
                            break;
                        }
                        Log.e("envio", "lbl " + linea + "***" + Ultimafoto);
                        if (!linea.equals(Ultimafoto)) {
                            Log.e("envio", "lbl 2" + linea + "***" + Ultimafoto);
                            Ultimafoto = linea.trim();
                            lbls.add(VariablesGlobales.directorioactual + "/LBLS/" + linea.substring(0, 50).trim());
                            posicLblCont[conteoPos] = conteo;
                        } else {
                            Log.e("envio", "lbl 3" + linea + "***" + Ultimafoto);

                            --conteo;
                            --conteoPos;
                        }
                    }
                }
            }
            r.close();

            if (lbls.size() > 0) {
                ArrayList filestoZip = new ArrayList(); //Contiene los archivos por comprimir

                for (String x : lbls) { //Recorrer cada jpg encontrado para añadirlo

                    filestoZip.add(new File(x));
                }
                respuesta = utils.CreaZip(RutaZip, filestoZip);

                Log.e("errora", "envio lbl " + respuesta);
                if (!respuesta.contains("✓")) {
                    mensajeT("Error Comprimiendo \n Archivos por enviar", msgLargo);
                    return;
                }

                Log.e("errora", procesandoenvioenHilos_CPCAN + " envio lbl1 " + comprobarconexiones(true));
                if (!comprobarconexiones(true)) return;

                if (procesandoenvioenHilos_chat) {
                    contadorChat = 0;
                    taskChat.cancel(true);
                }

                procesandoenvioenHilos_CPCAN = 1;
                try {
                    metodo = "EnviarLblsServer";
                    TaskHelper.execute(new AsyncCallWS(), metodo);
                    banderaWsOcupado = true;
                } catch (Exception ex) {
                    mensajeT(ex.getMessage(), msgLargo);
                    banderaWsOcupado = false;//Bandera conexion ocupada
                    utils.Log(logfile, "[Comunicaciones] EnviarLblsServer(): " + ex.getMessage());
                    procesandoenvioenHilos_CPCAN = 0;
                }
            } else {
                mensajeT("No hay fotografia(s) para enviar", msgLargo);
            }
        } catch (Exception ex) {
            mensajeT("Error en el envio de fotos \n " + ex.getMessage(), msgLargo);
            utils.Log(logfile, "[Comunicaciones] EnviarLblsServer().: " + ex.getMessage());
        }
    }

    public String EnviarLblsServerAsync() {
        File file = new File(RutaZip);

        try {
            WSSoap wsoap = new WSSoap(URL, paginaWs);
            String ArchivoAEnviarRecibir = rutaAdministrador.trim() + "Backuplbl" + "\\"; //D:ENRUTADOR_X/CIC0809/C1851011/
            String hash = utils.Md5Hash(RutaZip);
            Log.e("errora", ArchivoAEnviarRecibir + " directorio lbls " + file.getName());
            String nombremetodo = "VerificarSiexiste_Directorio_Archivo";//No usar la variable "metodo" pues es global
            String respuesta = wsoap.VerificarSiexisteDirectorioArchivo(nombremetodo, ArchivoAEnviarRecibir, file.getName());//Ax: Se comprueba si existe la ruta destino remota

            if (!respuesta.equals("true")) {
                return "Envio de Lbls, \n No se ha encontrado destino en el servidor!";
            }

            nombremetodo = "Terminal_ToServerReceive";
            respuesta = wsoap.TerminalToServerReceive(nombremetodo, ArchivoAEnviarRecibir, parseStringToInteger(esComprimido), RutaZip, trama);//Enviar Datos al servidor

            if (!(respuesta.equals("4") || respuesta.equals("1"))) {
                return "Envio de Lbls, \n No se pudo Enviar Archivo al servidor";
            }

            metodo = "Descomprime";
            respuesta = wsoap.Descomprimir(metodo, ArchivoAEnviarRecibir, ArchivoAEnviarRecibir + file.getName(), hash, serialPDA);

            if (!respuesta.equals("true")) {
                return "Envio de Lbls, \n No se pudo descomprimir remoto";
            }

            actualizaLbls();
            file.delete();
        } catch (Exception ex) {
            utils.Log(logfile, "[MenuDeLiquidacion]EnviarLblsServer(): " + ex.getMessage());
            return "Error al enviar lbls al servidor\n, intente de nuevo";
        } finally {
            banderaWsOcupado = false;//Bandera conexion ocupada
            procesandoenvioenHilos_CPCAN = 0;
        }
        metodo = "EnviarLblsServer";
        return "Proceso de Lbls Exitoso! ✓";
    }

    public void actualizaLbls() { //Recorre el archivo de fotos para actualizar los que si se fueron "Y"
        try {
            int desde = 51;
            int hasta = 52;
            String path = VariablesGlobales.directorioactual + "/LBLS/L" + Ciclo + Municipio + Seccion + Division;
            FileReader r = new FileReader(path); //Ax: se recorre el archivo para actualizar las eviadas
            File fileName = new File(path + "_temp");
            BufferedReader reader = new BufferedReader(r);
            String linea;
            int conteo = 0;

            while ((linea = reader.readLine()) != null) {
                conteo++;

                for (int i = 0; i < posicLblCont.length; i++) {
                    if (conteo == posicLblCont[i]) {
                        linea = linea.substring(0, desde) + "Y" + linea.substring(hasta);
                        continue;
                    }
                }
                utils.EscribirLinea(fileName, linea + "\r\n");
            }
            r.close();

            File fpath = new File(path);
            try {
                if (reader != null) reader.close();

                fpath.delete();
            } catch (Exception ex) {
                mensajeT("Error en la actualizacion de Lbls.. \n " + ex.getMessage(), msgLargo);
                utils.Log(logfile, "[Comunicaciones] actualizaLbls()..: " + ex.getMessage());
            }
            fileName.renameTo(fpath);
        } catch (Exception ex) {
            mensajeT("Error en la actualizacion de Lbls \n " + ex.getMessage(), msgLargo);
            utils.Log(logfile, "[Comunicaciones] actualizaLbls().: " + ex.getMessage());
        }
    }

    public void apagarWifi() {
        try {
            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);

            if (wifiManager.isWifiEnabled()) {
                wifiManager.setWifiEnabled(false);
            }
        } catch (Exception ex) {
            mensajeT("Error al Activar WIFI \n" + ex.getMessage(), msgLargo);
        }
    }

    static class TaskHelper {
        public static <P, T extends AsyncTask<P, ?, ?>> void execute(T task) {
            execute(task, (P[]) null);
        }

        @SuppressLint("NewApi")
        public static <P, T extends AsyncTask<P, ?, ?>> void execute(T task, P... params) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
                task.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, params);
            } else {
                task.execute(params);
            }
        }
    }

    private void comprobarBorradoBackup() { //Trata de borrar backup de 3 dias atras
        try {
            File directory = new File(VariablesGlobales.directorioBackUp.substring(0, VariablesGlobales.directorioBackUp.lastIndexOf("BACKUP") + 6));

            if (!directory.exists()) return;

            File[] files = directory.listFiles();
            Calendar time = Calendar.getInstance();
            time.add(Calendar.DAY_OF_YEAR, -2);

            for (File file : files) {
                if (file.isDirectory()) {
                    File[] files2 = file.listFiles();
                    if (files2.length == 0) {
                        file.delete();
                    } else {
                        borradoBackups(time, files2);
                    }
                } else {
                    Date lastModified = new Date(file.lastModified());
                    if (lastModified.before(time.getTime())) {
                        file.delete();
                    }
                }
            }
        } catch (Exception ex) {
            utils.Log(logfile, "comprobarBorradoBackup(): " + ex.getMessage());
        }
    }

    private void borradoBackups(Calendar time, File[] files) {
        for (File file : files) {
            Date lastModified = new Date(file.lastModified());//            Date x=time.getTime();            x=x;
            if (lastModified.before(time.getTime())) {
                file.delete();
            }
        }
    }

    public void borradoEnvios() {
        Log.e("errorev", "entra a borradoEnvios1");
        File Archivo1 = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOSGPRS.SDA");
        File Archivo2 = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/ENVIOGPRS" + serialPDA + ".SDA");
        File ArchivoNoEnviadosF = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/BKENVIOSGPRS.SDA");

        if (Archivo1.exists()) {
            Archivo1.delete();
        }
        if (Archivo2.exists()) {
            Archivo2.delete();
        }
        if (ArchivoNoEnviadosF.exists()) {
            ArchivoNoEnviadosF.delete();
        }
        Log.e("errorev", "entra a borradoEnvios2");
    }

    public void crearArchivoO() {
        File desc = new File(VariablesGlobales.directorioactual + "/DATOSDESALIDA/O" + Ciclo + Municipio + Seccion + Division + ".SDA"); //Ax: EJ: O108010.009
        utils.EscribirLinea(desc, "O" + Ciclo + Municipio + Seccion + Division);
    }

    /**
     * Esta funcion se encarga de mostrar una advertencia con un diseño personalizado
     **/

    public void mensajeAdmCnf(Activity activity, String msg, String tittle, int color_tp) {
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.custom_dialog);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        TextView text = (TextView) dialog.findViewById(R.id.txtMensaje);
        TextView text_tittle = (TextView) dialog.findViewById(R.id.tittle_msg);
        CardView card_view = (CardView) dialog.findViewById(R.id.cardview_dg);

        card_view.setBackgroundColor(Color.rgb(139, 228, 176)); // y este a un verde
        if (color_tp == 1) {
            entrega_carta = 0;
            card_view.setBackgroundColor(Color.rgb(178, 190, 229)); //Creo  que  este le cambia el color a azul
        }
        text_tittle.setText(tittle);
        text.setText(msg);

        Button dialogBtn_cancel = (Button) dialog.findViewById(R.id.btnClose);
        dialogBtn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (color_tp == 1) {
                    entrega_carta = 0;
                    abrirArchivosDeFacturacion();

                    if ((variables.direcciondelectura == variables.haciaadelante)) {
                        if (avanzarRegistro() == 0) {
                            retrocedeRegistro();
                        }
                    } else {
                        if (retrocedeRegistro() == 0) {
                            avanzarRegistro();
                        }
                    }

                    variables.numdigitos = 0;

                    if (indicadorManual == 0) {
                        if (VariablesGlobales.totalprediosleidos == infoClienteEntrada.getTotal_TablaEntradaClientes()) {
                            mensajeT("AAA. Proceso de Lecturas concluido ", msgLargo);
                            visualizarInformacionCliente(3);
                        } else
                            visualizarInformacionCliente(0);
                    }
                    cerrarArchivosFacturacion();
                }
            }
        });

        dialog.show();
    }

    //nuevo procedimiento
    public void tomarLector() {
        //nuevo__________________________________________________________________________________
        tablaEncabezado.setArchivo_TablaEncabezado(VariablesGlobales.directorioactual + "/DATOSDEENTRADA/GENERAL.TXT");
        File general = new File(tablaEncabezado.getArchivo_TablaEncabezado());
        if (general.exists()) {
            if (tablaEncabezado.abrir_TablaEncabezado(tablaEncabezado.getArchivo_TablaEncabezado())) {
                tablaEncabezado.lectura_TablaEncabezado(1);
                variables.setGlobaloperario(tablaEncabezado.gettablaEncabezado_LECTOR());
                VariablesGlobales.setDistanciagps(tablaEncabezado.getTablaEncabezado_distanciagps());
                lector = variables.getGlobaloperario();
                tablaEncabezado.Cerrar_TablaEncabezado();
            }
        }
    }

//fin de lo nuevo
}
