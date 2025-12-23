package com.example.myapplication;

import android.content.Context;
import android.util.Log;
import android.util.Xml;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;
import org.xmlpull.v1.XmlSerializer;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

public class AlmacenPuntuacionesXML_SAX implements AlmacenPuntuaciones {
    private static final String FICHERO = "puntuaciones.xml";
    private final Context contexto;
    private final ListaPuntuaciones lista;
    private boolean cargadaLista;

    public AlmacenPuntuacionesXML_SAX(Context contexto) {
        this.contexto = contexto;
        this.lista = new ListaPuntuaciones();
        this.cargadaLista = false;
    }

    @Override
    public void guardarPuntuacion(int puntos, String nombre, long fecha) {
        // Lee el fichero XML existente para no sobrescribir los datos antiguos.
        leerFicheroSiEsNecesario();

        // Añade la nueva puntuación a la lista en memoria.
        lista.nuevo(puntos, nombre, fecha);

        // Escribe la lista completa (antiguas + nueva) de nuevo en el fichero XML.
        try {
            lista.escribirXML(contexto.openFileOutput(FICHERO, Context.MODE_PRIVATE));
        } catch (Exception e) {
            Log.e("Asteroides", "Error al escribir XML", e);
        }
    }

    @Override
    public List<String> listaPuntuaciones(int cantidad) {
        // Lee el fichero XML si todavía no se ha cargado en memoria.
        leerFicheroSiEsNecesario();
        return lista.aListString();
    }

    private void leerFicheroSiEsNecesario() {
        if (cargadaLista) {
            return; // Ya está en memoria, no hacemos nada.
        }
        try {
            lista.leerXML(contexto.openFileInput(FICHERO));
            cargadaLista = true;
        } catch (FileNotFoundException e) {
            // Fichero no encontrado. Es normal la primera vez, no es un error.
        } catch (Exception e) {
            Log.e("Asteroides", "Error al leer XML", e);
        }
    }

    // ====================================================================================
    // CLASE INTERNA QUE GESTIONA LA LISTA Y EL PARSEO/ESCRITURA XML
    // ====================================================================================
    private class ListaPuntuaciones {

        private class Puntuacion {
            int puntos;
            String nombre;
            long fecha;
        }

        private List<Puntuacion> listaPuntuaciones;

        public ListaPuntuaciones() {
            listaPuntuaciones = new ArrayList<>();
        }

        public void nuevo(int puntos, String nombre, long fecha) {
            Puntuacion puntuacion = new Puntuacion();
            puntuacion.puntos = puntos;
            puntuacion.nombre = nombre;
            puntuacion.fecha = fecha;
            listaPuntuaciones.add(puntuacion);
        }

        public List<String> aListString() {
            List<String> result = new ArrayList<>();
            for (Puntuacion p : listaPuntuaciones) {
                result.add(p.puntos + " " + p.nombre);
            }
            return result;
        }

        // --- MÉTODOS Y CLASES DE XML MOVIDOS AQUÍ DENTRO ---

        public void leerXML(InputStream entrada) throws Exception {
            SAXParserFactory fabrica = SAXParserFactory.newInstance();
            SAXParser parser = fabrica.newSAXParser();
            XMLReader lector = parser.getXMLReader();
            ManejadorXML manejadorXML = new ManejadorXML();
            lector.setContentHandler(manejadorXML);
            lector.parse(new InputSource(entrada));
        }

        public void escribirXML(OutputStream salida) {
            XmlSerializer serializador = Xml.newSerializer();
            try {
                serializador.setOutput(salida, "UTF-8");
                serializador.startDocument("UTF-8", true);
                serializador.startTag("", "lista_puntuaciones");

                for (Puntuacion puntuacion : listaPuntuaciones) {
                    serializador.startTag("", "puntuacion");
                    serializador.attribute("", "fecha", String.valueOf(puntuacion.fecha));

                    serializador.startTag("", "nombre");
                    serializador.text(puntuacion.nombre);
                    serializador.endTag("", "nombre");

                    serializador.startTag("", "puntos");
                    serializador.text(String.valueOf(puntuacion.puntos));
                    serializador.endTag("", "puntos");

                    serializador.endTag("", "puntuacion");
                }

                serializador.endTag("", "lista_puntuaciones");
                serializador.endDocument();
            } catch (Exception e) {
                Log.e("Asteroides", "Error al escribir XML", e);
            }
        }

        class ManejadorXML extends DefaultHandler {
            private StringBuilder cadena;
            private Puntuacion puntuacion;

            @Override
            public void startDocument() throws SAXException {
                // Ahora accede a la variable correcta, la de la clase contenedora ListaPuntuaciones
                listaPuntuaciones.clear();
                cadena = new StringBuilder();
            }

            @Override
            public void startElement(String uri, String nombreLocal, String nombreCualif, Attributes atr) throws SAXException {
                cadena.setLength(0);
                if (nombreLocal.equals("puntuacion")) {
                    puntuacion = new Puntuacion();
                    puntuacion.fecha = Long.parseLong(atr.getValue("fecha"));
                }
            }

            @Override
            public void characters(char[] ch, int comienzo, int lon) {
                cadena.append(ch, comienzo, lon);
            }

            @Override
            public void endElement(String uri, String nombreLocal, String nombreCualif) throws SAXException {
                if (nombreLocal.equals("puntos")) {
                    puntuacion.puntos = Integer.parseInt(cadena.toString());
                } else if (nombreLocal.equals("nombre")) {
                    puntuacion.nombre = cadena.toString();
                } else if (nombreLocal.equals("puntuacion")) {
                    listaPuntuaciones.add(puntuacion);
                }
            }

        }
    }
}
