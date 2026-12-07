/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.modelo.servicio;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 *
 * @author cinth
 */
public class ServicioCorreo {

    private static final Logger REGISTRADOR = Logger.getLogger(ServicioCorreo.class.getName());
    private static final String SERVIDOR_SMTP = "smtp.gmail.com";
    private static final String PUERTO_SMTP = "587";

    private static String CORREO_REMITENTE;
    private static String CONTRASENA_REMITENTE ;

    private static class AutenticadorCorreo extends Authenticator {

        private final String usuario;
        private final String contrasena;

        public AutenticadorCorreo(String usuario, String contrasena) {
            this.usuario = usuario;
            this.contrasena = contrasena;
        }

        @Override
        protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(usuario, contrasena);
        }
    }

    static {
        Properties configuracion = new Properties();
        try (InputStream flujoEntrada = ServicioCorreo.class.getClassLoader()
        .getResourceAsStream("scme/modelo/database.properties")) {
            if (flujoEntrada != null) {
                configuracion.load(flujoEntrada);
                CORREO_REMITENTE = configuracion.getProperty("mail.user");
                CONTRASENA_REMITENTE = configuracion.getProperty("mail.password");
            } else {
                REGISTRADOR.log(Level.SEVERE,
                        "No se encontró el archivo 'configdb.properties' en el classpath.");
            }
        } catch (IOException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al cargar las propiedades de configuración de correo.", excepcion);
        }
    }

    private static Session crearSesionCorreo() throws MessagingException {
        if (CORREO_REMITENTE == null || CONTRASENA_REMITENTE == null) {
            REGISTRADOR.log(Level.SEVERE,
                    "Credenciales de correo no cargadas. Se cancela el envío.");
            throw new MessagingException("Las credenciales del servicio de correo no están configuradas.");
        }

        Properties propiedades = new Properties();
        propiedades.put("mail.smtp.auth", "true");
        propiedades.put("mail.smtp.starttls.enable", "true");
        propiedades.put("mail.smtp.host", SERVIDOR_SMTP);
        propiedades.put("mail.smtp.port", PUERTO_SMTP);
        propiedades.put("mail.smtp.ssl.trust", SERVIDOR_SMTP);

        return Session.getInstance(propiedades,
                new AutenticadorCorreo(CORREO_REMITENTE, CONTRASENA_REMITENTE));
    }

    /**
     * Envía las credenciales de acceso inicial cuando se da de alta un Estudiante o Personal.
     */
    public static void enviarCorreoBienvenida(String correoDestinatario,
            String nombreCompleto, String rolUsuario, String contrasenaTemporal) {
        try {
            Session sesion = crearSesionCorreo();
            Message mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(CORREO_REMITENTE));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDestinatario));
            mensaje.setSubject("Alta de Cuenta: Sistema de Coordinación Médica y Enseñanza (SCME)");

            StringBuilder contenidoHtml = new StringBuilder();
            contenidoHtml.append("<html><body style='font-family: Arial, sans-serif; color: #333333; line-height: 1.6; background-color: #f4f6f9; padding: 20px;'>");
            contenidoHtml.append("<div style='max-width: 550px; margin: 20px auto; background-color: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.05); border: 1px solid #eef2f5;'>");

            contenidoHtml.append("  <div style='background-color: #0c4c84; padding: 25px; text-align: center; color: #ffffff;'>");
            contenidoHtml.append("    <h2 style='margin: 0; font-size: 20px; font-weight: bold;'>Sistema de Coordinación Médica y Enseñanza</h2>");
            contenidoHtml.append("    <p style='margin: 6px 0 0 0; font-size: 12px; opacity: 0.9; text-transform: uppercase; letter-spacing: 1px;'>Unidad Médica de Enseñanza</p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='padding: 30px; background-color: #ffffff;'>");
            contenidoHtml.append("    <p style='margin-top: 0; font-size: 15px;'>Estimado(a) <b>").append(nombreCompleto).append("</b>,</p>");
            contenidoHtml.append("    <p style='font-size: 14px; color: #555555;'>Tu cuenta con el perfil de <b>").append(rolUsuario)
                    .append("</b> ha sido registrada con éxito en el sistema. Puedes ingresar utilizando las siguientes credenciales:</p>");

            contenidoHtml.append("    <div style='margin: 24px 0; padding: 20px; background-color: #f8f9fa; border-radius: 8px; border: 1px solid #ebedf0;'>");
            contenidoHtml.append("      <div style='margin-bottom: 12px;'>");
            contenidoHtml.append("        <span style='font-size: 14px; color: #666666; width: 105px; display: inline-block;'><b>Usuario:</b></span>");
            contenidoHtml.append("        <span style='font-family: monospace; font-size: 14px; color: #0c4c84; font-weight: bold; background-color: #e6f0fa; padding: 4px 8px; border-radius: 4px;'>")
                    .append(correoDestinatario).append("</span>");
            contenidoHtml.append("      </div>");
            contenidoHtml.append("      <div>");
            contenidoHtml.append("        <span style='font-size: 14px; color: #666666; width: 105px; display: inline-block;'><b>Contraseña:</b></span>");
            contenidoHtml.append("        <span style='font-family: monospace; font-size: 14px; color: #c82333; font-weight: bold; background-color: #fde8e8; padding: 4px 8px; border-radius: 4px;'>")
                    .append(contrasenaTemporal).append("</span>");
            contenidoHtml.append("      </div>");
            contenidoHtml.append("    </div>");

            contenidoHtml.append("    <p style='font-size: 13px; color: #555555;'>Por seguridad, recuerda actualizar tu contraseña periódicamente desde tu perfil.</p>");
            contenidoHtml.append("    <p style='color: #999999; font-size: 12px; margin-top: 25px; text-align: center; border-top: 1px solid #f0f2f5; padding-top: 15px;'><i>Mensaje automático institucional, por favor no respondas a este correo.</i></p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='background-color: #f8f9fa; padding: 15px; text-align: center; font-size: 11px; color: #777777; border-top: 1px solid #ebedf0;'>");
            contenidoHtml.append("    Unidad Médica de Enseñanza &bull; Coordinación Académica y Clínica");
            contenidoHtml.append("  </div>");
            contenidoHtml.append("</div>");
            contenidoHtml.append("</body></html>");

            mensaje.setContent(contenidoHtml.toString(), "text/html; charset=utf-8");
            Transport.send(mensaje);
            REGISTRADOR.log(Level.INFO, "Correo de bienvenida enviado a: {0}", correoDestinatario);

        } catch (MessagingException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al enviar el correo de bienvenida a: " + correoDestinatario, excepcion);
        }
    }

    /**
     * Envía el código temporal de verificación para restablecer la contraseña.
     */
    public static boolean enviarCorreoRecuperacion(String correoDestinatario, String codigoVerificacion) {
        boolean fueEnviado = false;

        try {
            Session sesion = crearSesionCorreo();
            Message mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(CORREO_REMITENTE));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDestinatario));
            mensaje.setSubject("Restablecer Contraseña - SCME");

            StringBuilder contenidoHtml = new StringBuilder();
            contenidoHtml.append("<html><body style='font-family: Arial, sans-serif; color: #333333; line-height: 1.6;'>");
            contenidoHtml.append("<div style='max-width: 600px; margin: 0 auto; border: 1px solid #dddddd; border-radius: 8px; overflow: hidden;'>");
            contenidoHtml.append("  <div style='background-color: #0c4c84; padding: 20px; text-align: center; color: #ffffff;'>");
            contenidoHtml.append("    <h2 style='margin: 0;'>Sistema de Coordinación Médica y Enseñanza</h2>");
            contenidoHtml.append("  </div>");
            contenidoHtml.append("  <div style='padding: 25px; background-color: #ffffff;'>");
            contenidoHtml.append("    <p>Estimado(a) usuario(a),</p>");
            contenidoHtml.append("    <p>Recibimos una solicitud para restablecer la contraseña de tu cuenta en el SCME.</p>");
            contenidoHtml.append("    <p>Introduce el siguiente <b>código de verificación</b> en la aplicación:</p>");
            contenidoHtml.append("    <div style='background-color: #f4f6f9; padding: 15px; text-align: center; font-size: 24px; font-weight: bold; letter-spacing: 3px; color: #0c4c84; border-radius: 4px; margin: 20px 0; border: 1px dashed #0c4c84;'>")
                    .append(codigoVerificacion).append("</div>");
            contenidoHtml.append("    <p style='color: #777777; font-size: 13px;'><i>Nota: Este código es de un solo uso y expirará en 15 minutos. Si no solicitaste este cambio, ignora este mensaje.</i></p>");
            contenidoHtml.append("  </div>");
            contenidoHtml.append("  <div style='background-color: #f4f6f9; padding: 15px; text-align: center; font-size: 11px; color: #777777; border-top: 1px solid #dddddd;'>");
            contenidoHtml.append("    Unidad Médica de Enseñanza &bull; Coordinación Académica y Clínica");
            contenidoHtml.append("  </div>");
            contenidoHtml.append("</div>");
            contenidoHtml.append("</body></html>");

            mensaje.setContent(contenidoHtml.toString(), "text/html; charset=utf-8");
            Transport.send(mensaje);
            REGISTRADOR.log(Level.INFO, "Código de recuperación enviado a: {0}", correoDestinatario);
            fueEnviado = true;

        } catch (MessagingException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al enviar el correo de recuperación a: " + correoDestinatario, excepcion);
        }

        return fueEnviado;
    }

    /**
     * Notifica al estudiante el resultado de la revisión de una constancia PDF de curso.
     */
    public static void enviarCorreoValidacionConstancia(String correoDestinatario,
            String nombreEstudiante, String nombreCurso, String estadoValidacion,
            String comentarios) throws MessagingException {

        Session sesion = crearSesionCorreo();

        try {
            Message mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(CORREO_REMITENTE));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDestinatario));
            mensaje.setSubject("Dictamen de Constancia de Curso - SCME");

            boolean esAprobada = "Aprobada".equalsIgnoreCase(estadoValidacion)
                    || "Aprobado".equalsIgnoreCase(estadoValidacion);
            String colorEtiqueta = esAprobada ? "#218838" : "#c82333";
            String textoComentarios = (comentarios == null || comentarios.trim().isEmpty())
                    ? "Sin observaciones adicionales."
                    : comentarios.trim().replace("\n", "<br/>");

            StringBuilder contenidoHtml = new StringBuilder();
            contenidoHtml.append("<html><body style='font-family: Arial, sans-serif; color: #333333; line-height: 1.6;'>");
            contenidoHtml.append("<div style='max-width: 600px; margin: 0 auto; border: 1px solid #dddddd; border-radius: 8px; overflow: hidden;'>");

            contenidoHtml.append("  <div style='background-color: #0c4c84; padding: 20px; text-align: center; color: #ffffff;'>");
            contenidoHtml.append("    <h2 style='margin: 0;'>Sistema de Coordinación Médica y Enseñanza</h2>");
            contenidoHtml.append("    <p style='margin: 5px 0 0 0; font-size: 14px; opacity: 0.9;'>Dictamen de Validación de Constancia</p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='padding: 25px; background-color: #ffffff;'>");
            contenidoHtml.append("    <p>Estimado(a) <b>").append(nombreEstudiante).append("</b>,</p>");
            contenidoHtml.append("    <p>El personal administrativo de enseñanza ha concluido la revisión de la constancia que cargaste en la plataforma.</p>");

            contenidoHtml.append("    <div style='margin: 20px 0; padding: 15px; background-color: #f8f9fa; border-left: 4px solid ")
                    .append(colorEtiqueta).append("; border-radius: 4px;'>");
            contenidoHtml.append("      <p style='margin: 0 0 8px 0;'><b>Curso:</b> ").append(nombreCurso).append("</p>");
            contenidoHtml.append("      <p style='margin: 0;'><b>Dictamen:</b> ");
            contenidoHtml.append("        <span style='background-color: ").append(colorEtiqueta)
                    .append("; color: #ffffff; padding: 3px 8px; border-radius: 4px; font-size: 12px; font-weight: bold;'>")
                    .append(estadoValidacion.toUpperCase()).append("</span>");
            contenidoHtml.append("      </p>");
            contenidoHtml.append("    </div>");

            contenidoHtml.append("    <p><b>Comentarios del revisor:</b></p>");
            contenidoHtml.append("    <div style='background-color: #f4f6f9; padding: 15px; border-radius: 4px; color: #555555; font-style: italic; border: 1px solid #e9ecef;'>")
                    .append(textoComentarios).append("</div>");

            if (!esAprobada) {
                contenidoHtml.append("    <p style='margin-top: 20px; color: #c82333; font-weight: bold;'>Nota: Al haber sido rechazada, debes atender las observaciones y volver a cargar el archivo PDF correspondiente en el sistema.</p>");
            }

            contenidoHtml.append("    <p style='color: #777777; font-size: 13px; margin-top: 25px;'><i>Mensaje automático institucional, por favor no respondas a este correo.</i></p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='background-color: #f4f6f9; padding: 15px; text-align: center; font-size: 11px; color: #777777; border-top: 1px solid #dddddd;'>");
            contenidoHtml.append("    Unidad Médica de Enseñanza &bull; Coordinación Académica y Clínica");
            contenidoHtml.append("  </div>");
            contenidoHtml.append("</div>");
            contenidoHtml.append("</body></html>");

            mensaje.setContent(contenidoHtml.toString(), "text/html; charset=utf-8");
            Transport.send(mensaje);
            REGISTRADOR.log(Level.INFO, "Notificación de constancia enviada a: {0}", correoDestinatario);

        } catch (MessagingException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al enviar dictamen de constancia a: " + correoDestinatario, excepcion);
            throw excepcion;
        }
    }

    /**
     * Notifica al estudiante una nueva asignación (Área Clínica, Tutor Médico, Curso o Guardia).
     */
    public static void enviarCorreoAsignacion(String correoDestinatario,
            String nombreEstudiante, String tipoAsignacion, String nombreAsignado,
            String detallesAdicionales) {
        try {
            Session sesion = crearSesionCorreo();
            Message mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(CORREO_REMITENTE));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDestinatario));
            mensaje.setSubject("Notificación de Asignación (" + tipoAsignacion + ") - SCME");

            String textoDetalles = (detallesAdicionales == null || detallesAdicionales.trim().isEmpty())
                    ? "Consulta los detalles completos ingresando a tu portal en el sistema."
                    : detallesAdicionales.trim().replace("\n", "<br/>");

            StringBuilder contenidoHtml = new StringBuilder();
            contenidoHtml.append("<html><body style='font-family: Arial, sans-serif; color: #333333; line-height: 1.6;'>");
            contenidoHtml.append("<div style='max-width: 600px; margin: 0 auto; border: 1px solid #dddddd; border-radius: 8px; overflow: hidden;'>");

            contenidoHtml.append("  <div style='background-color: #0c4c84; padding: 20px; text-align: center; color: #ffffff;'>");
            contenidoHtml.append("    <h2 style='margin: 0;'>Sistema de Coordinación Médica y Enseñanza</h2>");
            contenidoHtml.append("    <p style='margin: 5px 0 0 0; font-size: 14px; opacity: 0.9;'>Orden de Asignación Académica / Clínica</p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='padding: 25px; background-color: #ffffff;'>");
            contenidoHtml.append("    <p>Estimado(a) <b>").append(nombreEstudiante).append("</b>,</p>");
            contenidoHtml.append("    <p>La Coordinación Médica de Enseñanza te informa que se ha registrado una nueva asignación en tu historial:</p>");

            contenidoHtml.append("    <div style='margin: 20px 0; padding: 15px; background-color: #f8f9fa; border-left: 4px solid #0c4c84; border-radius: 4px;'>");
            contenidoHtml.append("      <p style='margin: 0 0 8px 0;'><b>Tipo de Asignación:</b> ").append(tipoAsignacion).append("</p>");
            contenidoHtml.append("      <p style='margin: 0;'><b>Asignado a:</b> ").append(nombreAsignado).append("</p>");
            contenidoHtml.append("    </div>");

            contenidoHtml.append("    <p><b>Detalles e indicaciones:</b></p>");
            contenidoHtml.append("    <div style='background-color: #f4f6f9; padding: 15px; border-radius: 4px; color: #555555; border: 1px solid #e9ecef;'>")
                    .append(textoDetalles).append("</div>");

            contenidoHtml.append("    <p style='color: #777777; font-size: 13px; margin-top: 25px;'><i>Mensaje automático institucional, por favor no respondas a este correo.</i></p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='background-color: #f4f6f9; padding: 15px; text-align: center; font-size: 11px; color: #777777; border-top: 1px solid #dddddd;'>");
            contenidoHtml.append("    Unidad Médica de Enseñanza &bull; Coordinación Académica y Clínica");
            contenidoHtml.append("  </div>");
            contenidoHtml.append("</div>");
            contenidoHtml.append("</body></html>");

            mensaje.setContent(contenidoHtml.toString(), "text/html; charset=utf-8");
            Transport.send(mensaje);
            REGISTRADOR.log(Level.INFO, "Notificación de asignación enviada a: {0}", correoDestinatario);

        } catch (MessagingException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al enviar notificación de asignación a: " + correoDestinatario, excepcion);
        }
    }

    /**
     * Notifica modificaciones en el horario de rotación o guardia clínica del estudiante.
     */
    public static void enviarCorreoActualizacionHorario(String correoDestinatario,
            String nombreEstudiante, String areaClinica, String nuevoHorario, String motivoCambio) {
        try {
            Session sesion = crearSesionCorreo();
            Message mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(CORREO_REMITENTE));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDestinatario));
            mensaje.setSubject("Actualización de Horario / Guardia Clínica - SCME");

            StringBuilder contenidoHtml = new StringBuilder();
            contenidoHtml.append("<html><body style='font-family: Arial, sans-serif; color: #333333; line-height: 1.6;'>");
            contenidoHtml.append("<div style='max-width: 600px; margin: 0 auto; border: 1px solid #dddddd; border-radius: 8px; overflow: hidden;'>");

            contenidoHtml.append("  <div style='background-color: #0c4c84; padding: 20px; text-align: center; color: #ffffff;'>");
            contenidoHtml.append("    <h2 style='margin: 0;'>Sistema de Coordinación Médica y Enseñanza</h2>");
            contenidoHtml.append("    <p style='margin: 5px 0 0 0; font-size: 14px; opacity: 0.9;'>Aviso de Modificación de Horario</p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='padding: 25px; background-color: #ffffff;'>");
            contenidoHtml.append("    <p>Estimado(a) <b>").append(nombreEstudiante).append("</b>,</p>");
            contenidoHtml.append("    <p>Se ha realizado una actualización en tu programación de asistencia dentro de la unidad médica:</p>");

            contenidoHtml.append("    <div style='margin: 20px 0; padding: 15px; background-color: #f8f9fa; border-left: 4px solid #e0a800; border-radius: 4px;'>");
            contenidoHtml.append("      <p style='margin: 0 0 8px 0;'><b>Área Clínica:</b> ").append(areaClinica).append("</p>");
            contenidoHtml.append("      <p style='margin: 0;'><b>Horario Vigente:</b> ").append(nuevoHorario).append("</p>");
            contenidoHtml.append("    </div>");

            contenidoHtml.append("    <p><b>Motivo de la actualización:</b></p>");
            contenidoHtml.append("    <div style='background-color: #f4f6f9; padding: 15px; border-radius: 4px; color: #555555; font-style: italic; border: 1px solid #e9ecef;'>")
                    .append(motivoCambio.replace("\n", "<br/>")).append("</div>");

            contenidoHtml.append("    <p style='color: #777777; font-size: 13px; margin-top: 25px;'><i>Mensaje automático institucional, por favor no respondas a este correo.</i></p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='background-color: #f4f6f9; padding: 15px; text-align: center; font-size: 11px; color: #777777; border-top: 1px solid #dddddd;'>");
            contenidoHtml.append("    Unidad Médica de Enseñanza &bull; Coordinación Académica y Clínica");
            contenidoHtml.append("  </div>");
            contenidoHtml.append("</div>");
            contenidoHtml.append("</body></html>");

            mensaje.setContent(contenidoHtml.toString(), "text/html; charset=utf-8");
            Transport.send(mensaje);
            REGISTRADOR.log(Level.INFO, "Aviso de cambio de horario enviado a: {0}", correoDestinatario);

        } catch (MessagingException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al enviar aviso de cambio de horario a: " + correoDestinatario, excepcion);
        }
    }
    
    /**
     * Notifica al miembro del personal que su cuenta fue vinculada a este correo
     * e indica cómo establecer su contraseña mediante el flujo de recuperación.
     */
    public static void enviarCorreoActualizacionCorreo(String correoDestinatario,
            String nombreCompleto, String rolUsuario) {
        try {
            Session sesion = crearSesionCorreo();
            Message mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(CORREO_REMITENTE));
            mensaje.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDestinatario));
            mensaje.setSubject("Actualización de Correo Institucional - SCME");

            StringBuilder contenidoHtml = new StringBuilder();
            contenidoHtml.append("<html><body style='font-family: Arial, sans-serif; color: #333333; line-height: 1.6; background-color: #f4f6f9; padding: 20px;'>");
            contenidoHtml.append("<div style='max-width: 550px; margin: 20px auto; background-color: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 15px rgba(0,0,0,0.05); border: 1px solid #eef2f5;'>");

            contenidoHtml.append("  <div style='background-color: #0c4c84; padding: 25px; text-align: center; color: #ffffff;'>");
            contenidoHtml.append("    <h2 style='margin: 0; font-size: 20px; font-weight: bold;'>Sistema de Coordinación Médica y Enseñanza</h2>");
            contenidoHtml.append("    <p style='margin: 6px 0 0 0; font-size: 12px; opacity: 0.9; text-transform: uppercase; letter-spacing: 1px;'>Unidad Médica de Enseñanza</p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='padding: 30px; background-color: #ffffff;'>");
            contenidoHtml.append("    <p style='margin-top: 0; font-size: 15px;'>Estimado(a) <b>").append(nombreCompleto).append("</b>,</p>");
            contenidoHtml.append("    <p style='font-size: 14px; color: #555555;'>Te informamos que tu cuenta con el perfil de <b>").append(rolUsuario)
                    .append("</b> en el SCME ha sido vinculada a esta dirección de correo electrónico.</p>");

            contenidoHtml.append("    <div style='margin: 20px 0; padding: 16px; background-color: #f8f9fa; border-radius: 8px; border: 1px solid #ebedf0;'>");
            contenidoHtml.append("      <div style='margin-bottom: 10px;'>");
            contenidoHtml.append("        <span style='font-size: 14px; color: #666666;'><b>Usuario de acceso:</b> </span>");
            contenidoHtml.append("        <span style='font-family: monospace; font-size: 14px; color: #0c4c84; font-weight: bold; background-color: #e6f0fa; padding: 4px 8px; border-radius: 4px;'>")
                    .append(correoDestinatario).append("</span>");
            contenidoHtml.append("      </div>");
            contenidoHtml.append("      <p style='margin: 0; font-size: 13px; color: #444444;'>Para configurar tu contraseña de ingreso, abre la aplicación SCME y selecciona la opción <b>\"¿Olvidaste tu contraseña?\"</b> en la pantalla de inicio de sesión para recibir un código de verificación.</p>");
            contenidoHtml.append("    </div>");

            contenidoHtml.append("    <p style='color: #999999; font-size: 12px; margin-top: 25px; text-align: center; border-top: 1px solid #f0f2f5; padding-top: 15px;'><i>Mensaje automático institucional, por favor no respondas a este correo.</i></p>");
            contenidoHtml.append("  </div>");

            contenidoHtml.append("  <div style='background-color: #f8f9fa; padding: 15px; text-align: center; font-size: 11px; color: #777777; border-top: 1px solid #ebedf0;'>");
            contenidoHtml.append("    Unidad Médica de Enseñanza &bull; Coordinación Académica y Clínica");
            contenidoHtml.append("  </div>");
            contenidoHtml.append("</div>");
            contenidoHtml.append("</body></html>");

            mensaje.setContent(contenidoHtml.toString(), "text/html; charset=utf-8");
            Transport.send(mensaje);
            REGISTRADOR.log(Level.INFO,
                    "Notificación de actualización de correo enviada a: {0}", correoDestinatario);

        } catch (MessagingException excepcion) {
            REGISTRADOR.log(Level.SEVERE,
                    "Error al enviar notificación de actualización de correo a: " + correoDestinatario,
                    excepcion);
        }
    }
}