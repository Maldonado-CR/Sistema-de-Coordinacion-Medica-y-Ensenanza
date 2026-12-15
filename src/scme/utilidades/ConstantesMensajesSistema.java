/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package scme.utilidades;

/**
 *
 * @author Maria Jose
 */
public final class ConstantesMensajesSistema {
    
    public static final String ERROR_CONEXION_BASEDATOS = "Error de conexión a la base "
            + "de datos, inténtelo más tarde.";

    public static final String ERROR_CARGAR_DATOS_FORMULARIO = "Error al cargar los datos "
            + "del formulario, inténtelo más tarde.";

    public static final String ESTUDIANTE_REGISTRADO = "Se ha registrado con éxito "
            + "al estudiante.";

    public static final String ERROR_REGISTRO_ESTUDIANTE = "No se pudo completar el registro"
            + " del estudiante, intente más tarde.";

    public static final String ESTUDIANTE_ACTUALIZADO = "Los datos del estudiante se "
            + "han actualizado correctamente.";

    public static final String ERROR_ACTUALIZAR_ESTUDIANTE = "No se pudo actualizar la "
            + "información del estudiante.";

    public static final String ASIGNACION_AREA_REGISTRADA = "El área clínica se ha "
            + "asignado correctamente al estudiante.";

    public static final String ERROR_ASIGNACION_AREA = "No se pudo completar la asignación "
            + "del área clínica, intente más tarde.";

    public static final String AREA_SIN_CUPO = "El área seleccionada ya alcanzó su "
            + "capacidad máxima de estudiantes.";

    public static final String ESTUDIANTE_YA_ASIGNADO_PERIODO = "El estudiante ya cuenta "
            + "con un área clínica asignada en este periodo escolar.";

    public static final String CAMPOS_OBLIGATORIOS_ASIGNACION = "Debe seleccionar un "
            + "estudiante, un área clínica, el periodo y la fecha de inicio.";

    public static final String ERROR_INTEGRIDAD_DATOS = "Error en la integridad de los "
            + "datos, inténtelo más tarde.";

    public static final String CURSO_REGISTRADO = "El curso se ha registrado "
            + "correctamente.";

    public static final String ERROR_REGISTRO_CURSO = "No se pudo completar el registro "
            + "del curso, intente más tarde.";

    public static final String CURSO_DUPLICADO_PERIODO = "Ya existe un curso registrado "
            + "con el mismo nombre en este periodo escolar.";

    public static final String LIMITE_CURSOS_PERIODO = "Se ha alcanzado el límite máximo "
            + "de cursos permitidos en este periodo escolar.";

    public static final String CAMPOS_OBLIGATORIOS_CURSO = "Debe completar todos los "
            + "campos obligatorios del curso.";

    public static final String CUPO_CURSO_INVALIDO = "El cupo máximo del curso debe "
            + "ser un número entero mayor a cero y menor a 51.";
    public static final String ERROR_CARGAR_GUARDIAS = "Error al cargar el listado "
            + "de guardias registradas, inténtelo más tarde.";

    public static final String GUARDIA_REGISTRADA = "La guardia clínica se ha "
            + "programado correctamente.";

    public static final String ERROR_REGISTRO_GUARDIA = "No se pudo completar el "
            + "registro de la guardia clínica, intente más tarde.";

    public static final String GUARDIA_MODIFICADA = "Los datos de la guardia clínica "
            + "se han actualizado correctamente.";

    public static final String ERROR_MODIFICAR_GUARDIA = "No se pudo actualizar la "
            + "información de la guardia clínica.";

    public static final String GUARDIA_EMPALMADA = "El estudiante ya tiene una guardia "
            + "programada que se empalma con el horario seleccionado.";

    public static final String RANGO_HORAS_GUARDIA_INVALIDO = "La duración de la guardia "
            + "debe ser de mínimo 20 horas y máximo 100 horas.";

    public static final String FECHAS_GUARDIA_INVALIDAS = "La fecha y hora de fin "
            + "deben ser posteriores a la fecha y hora de inicio.";

    public static final String CAMPOS_OBLIGATORIOS_GUARDIA = "Debe completar todos los "
            + "campos obligatorios de la guardia clínica.";

    public static final String SIN_HORARIOS_ASIGNADOS = "No cuenta con turnos clínicos "
            + "regulares asignados actualmente.";

    public static final String SIN_GUARDIAS_PROGRAMADAS = "No se encontraron guardias "
            + "clínicas registradas con el filtro seleccionado.";

    public static final String ERROR_CARGAR_CATALOGOS = "Error al cargar los catálogos "
            + "del sistema, inténtelo más tarde.";

    public static final String PERSONAL_REGISTRADO = "El miembro del personal se ha "
            + "registrado correctamente.";

    public static final String ERROR_REGISTRO_PERSONAL = "No se pudo completar el "
            + "registro del personal, intente más tarde.";

    public static final String PERSONAL_ACTUALIZADO = "Los datos del personal se han "
            + "actualizado correctamente.";

    public static final String ERROR_ACTUALIZAR_PERSONAL = "No se pudo actualizar la "
            + "información del personal.";

    public static final String CORREO_DUPLICADO = "El correo electrónico ingresado ya "
            + "se encuentra registrado en el sistema.";

    public static final String CAMPOS_OBLIGATORIOS_PERSONAL = "Debe completar todos "
            + "los campos obligatorios del personal.";

    public static final String CONTRASENA_INVALIDA_PERSONAL = "La contraseña debe tener "
            + "minimo 12 caracteres alfanuméricos.";

    public static final String PERSONAL_NO_ENCONTRADO = "No se encontró ningún miembro "
            + "del personal con el criterio ingresado.";

    public static final String CAMPOS_VACIOS_LOGIN = "Los campos están vacíos.";

    public static final String CREDENCIALES_INCORRECTAS = "Correo electrónico y/o contraseña "
            + "incorrectos.\nFavor de verificar la información.";

    public static final String BIENVENIDA_USUARIO = "Bienvenido(a) %s al Sistema de "
            + "Coordinación Médica y Enseñanza.";

    public static final String CUENTA_BLOQUEADA = "Tu cuenta se encuentra bloqueada por "
            + "seguridad.\nContacta a la Coordinación Académica o restablece tu contraseña.";

    public static final String CUENTA_INACTIVA = "Lo sentimos, tu cuenta ha sido "
            + "desactivada.\nAcude a la Unidad Médica de Enseñanza para más información.";

    public static final String ESTADO_CUENTA_INVALIDO = "Estado de cuenta no válido. "
            + "Contacta al administrador.";

    public static final String ERROR_ACTUALIZAR_CONTRASENA = "Error al actualizar la "
            + "contraseña en la base de datos, inténtelo más tarde.";

    public static final String CORREO_OBLIGATORIO_RECUPERACION = "Ingresa tu correo "
            + "electrónico institucional.";

    public static final String CUENTA_NO_ENCONTRADA_CORREO = "No existe ninguna cuenta "
            + "asociada a ese correo electrónico.";

    public static final String CUENTA_DESACTIVADA_RECUPERACION = "La cuenta se encuentra "
            + "desactivada. Acude a la Coordinación Académica.";

    public static final String ERROR_ENVIO_CORREO_VERIFICACION = "No se pudo enviar el "
            + "correo de verificación. Verifica tu conexión e inténtalo de nuevo.";

    public static final String CODIGO_VERIFICACION_ENVIADO = "Código enviado a %s. "
            + "Tienes %d minutos para utilizarlo.";

    public static final String SOLICITAR_CODIGO_PRIMERO = "Primero debes solicitar un "
            + "código de verificación.";

    public static final String CAMPOS_VACIOS_RESTABLECER = "Completa todos los campos "
            + "para restablecer tu contraseña.";

    public static final String CODIGO_VERIFICACION_EXPIRADO = "El código de verificación "
            + "ha expirado. Solicita uno nuevo.";

    public static final String CODIGO_VERIFICACION_INCORRECTO = "El código de verificación "
            + "ingresado es incorrecto.";

    public static final String LONGITUD_MINIMA_CONTRASENA_INVALIDA = "La nueva contraseña "
            + "debe tener al menos %d caracteres.";

    public static final String CONTRASENAS_NO_COINCIDEN = "Las contraseñas no coinciden.";

    public static final String CONTRASENA_RESTABLECIDA_EXITO = "Tu contraseña ha sido "
            + "actualizada correctamente. Ya puedes iniciar sesión.";

    public static final String INGRESAR_CREDENCIALES_LOGIN = "Por favor, ingresa tu "
            + "matrícula/correo y contraseña.";

    public static final String TITULO_ACCESO_RESTRINGIDO = "Acceso Restringido";

    public static final String TITULO_ERROR_SERVIDOR = "Error de Servidor";

    public static final String TITULO_ERROR_ROL = "Error de Rol";

    public static final String ROL_USUARIO_NO_VALIDO = "El usuario no tiene un rol "
            + "válido asignado.";

    public static final String TITULO_ERROR_NAVEGACION = "Error de Navegación";

    public static final String ERROR_ABRIR_PANTALLA_PRINCIPAL = "No se pudo abrir la "
            + "pantalla principal del sistema.";

    public static final String ERROR_ABRIR_RECUPERACION = "No se pudo abrir la "
            + "pantalla de recuperación.";

    public static final String TUTOR_ASIGNADO = "Se ha asignado el tutor al estudiante correctamente.";

    public static final String ERROR_ASIGNAR_TUTOR = "No se pudo completar la asignación del tutor. "
            + "Inténtelo más tarde.";

    public static final String ASISTENCIA_REGISTRADA = "La asistencia se registró correctamente.";

    public static final String ERROR_REGISTRAR_ASISTENCIA = "No se pudo completar el registro "
            + "de la asistencia, inténtelo más tarde.";

    public static final String VERIFICANDO_Y_ENVIANDO_CODIGO = "Verificando cuenta y "
            + "enviando código...";

    public static final String ERROR_INESPERADO_SERVIDOR = "Error inesperado en el "
            + "servidor.";

    public static final String TITULO_CONTRASENA_ACTUALIZADA = "Contraseña Actualizada";

    public static final String ERROR_CARGAR_INICIO_SESION = "No se pudo cargar la "
            + "pantalla de inicio de sesión.";

    public static final String FECHA_INICIO_ASIGNACION_INVALIDA = "La fecha de inicio "
            + "de la asignación no tiene un formato válido (AAAA-MM-DD).";

    public static final String CORREO_FORMATO_INVALIDO = "El formato del correo "
            + "electrónico no es válido.";

    public static final String CUPO_TUTORADOS_INVALIDO = "El cupo de tutorados debe "
            + "estar entre 1 y 20 estudiantes.";

    public static final String CRITERIO_BUSQUEDA_PERSONAL_VACIO = "Ingrese un nombre "
            + "o correo electrónico para buscar al personal.";

    public static final String CONSTANCIA_REGISTRADA = "La constancia se ha enviado correctamente.";

    public static final String ERROR_REGISTRAR_CONSTANCIA = "No se pudo guardar la constancia, "
            + "inténtelo más tarde.";

    public static final String CONSTANCIA_VALIDADA = "El dictamen de la constancia se ha "
            + "registrado correctamente.";

    public static final String ERROR_VALIDAR_CONSTANCIA = "No se pudo registrar el dictamen "
            + "de la constancia, inténtelo más tarde.";

    public static final String CALIFICACION_ASIGNADA = "La calificación final se guardó "
            + "exitosamente.";

    public static final String ERROR_ASIGNAR_CALIFICACION = "No se pudo guardar la calificación final, "
            + "por favor inténtelo más tarde.";

    public static final String DOCUMENTO_REGISTRADO = "El documento generado se ha registrado "
            + "correctamente.";

    public static final String ERROR_REGISTRAR_DOCUMENTO = "No se pudo registrar el documento "
            + "generado, inténtelo nuevamente.";

    public static final String CAMPOS_OBLIGATORIOS_ESTUDIANTE = "Debe completar todos los "
            + "campos obligatorios del estudiante.";

    public static final String MATRICULA_FORMATO_INVALIDO = "La matrícula debe iniciar con "
            + "la letra 'S' mayúscula seguida exactamente de 8 dígitos (ejemplo: S24013296).";

    public static final String MATRICULA_DUPLICADA = "La matrícula ingresada ya se encuentra "
            + "registrada en el sistema.";

    public static final String FECHAS_ESTANCIA_INVALIDAS = "La fecha de egreso debe ser "
            + "posterior a la fecha de ingreso.";

    public static final String CAMPOS_OBLIGATORIOS_ASIGNACION_TUTOR = "Debe seleccionar "
            + "un estudiante, un tutor y la fecha de inicio de la asignación.";

    public static final String FECHAS_ASIGNACION_TUTOR_INVALIDAS = "La fecha de fin "
            + "de la asignación debe ser posterior a la fecha de inicio.";

    public static final String TUTOR_SIN_CUPO = "El tutor seleccionado ya alcanzó el "
            + "límite máximo de 20 estudiantes asignados.";

    public static final String CAMPOS_OBLIGATORIOS_ASISTENCIA = "Debe completar todos "
            + "los datos obligatorios para registrar la asistencia.";

    public static final String TIPO_REGISTRO_ASISTENCIA_INVALIDO = "El tipo de registro "
            + "debe ser 'Entrada' o 'Salida'.";

    public static final String ORIGEN_ASISTENCIA_INVALIDO = "El origen de la asistencia "
            + "debe ser 'Normal' o 'Extemporánea'.";

    public static final String DATOS_EXTEMPORANEA_OBLIGATORIOS = "Para una asistencia "
            + "extemporánea debe indicar la fecha y hora, el motivo y el usuario "
            + "administrativo responsable.";

    public static final String ASISTENCIA_ENTRADA_DUPLICADA = "El estudiante ya cuenta "
            + "con una entrada registrada pendiente de salida.";

    public static final String ASISTENCIA_SALIDA_SIN_ENTRADA = "No se puede registrar "
            + "una salida sin haber registrado previamente una entrada.";

    public static final String CAMPOS_OBLIGATORIOS_CONSTANCIA = "Debe seleccionar el "
            + "curso inscrito y el archivo PDF de la constancia.";

    public static final String FORMATO_ARCHIVO_PDF_INVALIDO = "El archivo seleccionado "
            + "debe estar exclusivamente en formato PDF (.pdf).";

    public static final String ARCHIVO_CONSTANCIA_NO_ENCONTRADO = "No se encontró el "
            + "archivo seleccionado en la ruta especificada.";

    public static final String TAMANO_ARCHIVO_PDF_EXCEDIDO = "El archivo PDF no debe "
            + "exceder el límite máximo de 10 MB.";

    public static final String DATOS_VALIDACION_CONSTANCIA_INVALIDOS = "Debe seleccionar "
            + "una constancia válida y un revisor autorizado.";

    public static final String ESTATUS_VALIDACION_INVALIDO = "El dictamen de la "
            + "constancia debe ser 'Aprobada' o 'Rechazada'.";

    public static final String CONSTANCIA_VALIDADA_SIN_CORREO = "El dictamen de la "
            + "constancia se registró correctamente, pero no se pudo enviar la "
            + "notificación por correo electrónico.";

    public static final String INSCRIPCION_INVALIDA = "Debe seleccionar una inscripción "
            + "válida para asignar la calificación.";

    public static final String CALIFICACION_OBLIGATORIA = "Debe ingresar la calificación "
            + "final del estudiante.";

    public static final String CALIFICACION_FUERA_DE_RANGO = "La calificación final debe "
            + "estar en un rango de 0.0 a 10.0.";

    public static final String CAMPOS_OBLIGATORIOS_DOCUMENTO = "Debe completar todos "
            + "los datos obligatorios del documento generado.";

    public static final String ARCHIVO_DOCUMENTO_NO_ENCONTRADO = "No se encontró el "
            + "archivo PDF generado en la ruta especificada o el archivo está vacío.";

    public static final String TITULO_REGISTRO_PERSONAL = "Registro de Personal";

    public static final String TITULO_VALIDACION_PERSONAL = "Validación de Datos";

    public static final String TITULO_BUSQUEDA_PERSONAL = "Búsqueda de Personal";

    public static final String TITULO_MODIFICACION_PERSONAL = "Modificación de Personal";

    public static final String SELECCIONAR_PERSONAL_MODIFICAR = "Primero busque y "
            + "seleccione un miembro del personal antes de guardar cambios.";
    public static final String TITULO_ASIGNACION_AREA = "Asignación de Área Clínica";

    public static final String TITULO_VALIDACION_ASIGNACION = "Validación de Asignación";

    public static final String TITULO_REGISTRO_CURSO = "Registro de Curso";

    public static final String TITULO_VALIDACION_CURSO = "Validación de Curso";

    public static final String CUPO_MAXIMO_INVALIDO = "El cupo máximo debe ser un "
            + "número entero mayor a cero.";

    public static final String TITULO_REGISTRO_GUARDIA = "Registro de Guardia Clínica";

    public static final String TITULO_VALIDACION_GUARDIA = "Validación de Guardia";

    public static final String FORMATO_HORA_INVALIDO = "Las horas de inicio y fin deben "
            + "capturarse en formato válido de 24 horas (HH:MM), por ejemplo 08:00 o 20:00.";

    public static final String RANGO_FECHA_HORA_GUARDIA_INVALIDO = "La fecha y hora de fin "
            + "deben ser posteriores a la fecha y hora de inicio de la guardia.";

    public static final String ESTUDIANTE_SIN_AREA_VIGENTE = "El estudiante seleccionado "
            + "no cuenta con un área clínica vigente asignada.";

    public static final String HORAS_GUARDIA_INVALIDAS = "La duración de la guardia "
            + "debe ser de al menos una hora completa.";

    public static final String GUARDIA_REGISTRADA_EXITO = "La guardia clínica se "
            + "programó correctamente.";

    public static final String ERROR_REGISTRAR_GUARDIA = "No fue posible registrar la "
            + "guardia clínica en la base de datos.";

    public static final String SELECCIONAR_GUARDIA_MODIFICAR = "Seleccione una guardia "
            + "de la lista antes de guardar cambios.";

    public static final String ESTATUS_GUARDIA_OBLIGATORIO = "Debe seleccionar un "
            + "estatus válido para la guardia.";

    public static final String GUARDIA_MODIFICADA_EXITO = "Los datos de la guardia "
            + "clínica se actualizaron correctamente.";

    public static final String SIN_GUARDIAS_REGISTRADAS = "No se encontraron horarios "
            + "o guardias clínicas que coincidan con los criterios de búsqueda.";

    public static final String TITULO_MODIFICACION_GUARDIA = "Modificación de Guardia Clínica";

    public static final String PERSONAL_ACTUALIZADO_CORREO_ENVIADO = "Los datos del personal "
            + "se actualizaron correctamente y se envió una notificación al nuevo correo "
            + "con las instrucciones para establecer su contraseña.";

    public static final String TITULO_VALIDACION_DATOS = "Validación de Datos";

    public static final String TITULO_REGISTRO_ESTUDIANTE = "Registro de Estudiante";

    public static final String TITULO_BUSQUEDA_ESTUDIANTE = "Búsqueda de Estudiante";

    public static final String TITULO_ACTUALIZACION_ESTUDIANTE
            = "Actualización de Estudiante";

    public static final String CRITERIO_BUSQUEDA_ESTUDIANTE_VACIO = "Ingrese una "
            + "matrícula para buscar al estudiante.";

    public static final String ESTUDIANTE_NO_ENCONTRADO = "No se encontró ningún "
            + "estudiante registrado con la matrícula ingresada.";

    public static final String BUSCAR_ESTUDIANTE_PRIMERO = "Primero debe buscar y "
            + "cargar un estudiante antes de guardar cambios.";

    public static final String ERROR_BUSCAR_ESTUDIANTE = "Error al consultar el "
            + "estudiante por matrícula.";

    public static final String TITULO_ASIGNACION_TUTOR
            = "Asignación de Tutor Clínico";
    public static final String TITULO_REGISTRO_ASISTENCIA
            = "Registro de Asistencia";
    public static final String TITULO_CONSTANCIA = "Gestión de Constancias";
    public static final String TITULO_VALIDACION_CONSTANCIA
            = "Validación de Constancias";
    public static final String TITULO_CALIFICACIONES
            = "Asignación de Calificaciones";
    public static final String TITULO_REPORTES = "Generación de Reportes";

    public static final String SELECCIONAR_CONSTANCIA_VALIDAR
            = "Seleccione una constancia pendiente antes de emitir un dictamen.";
    public static final String MOTIVO_RECHAZO_OBLIGATORIO
            = "Debe escribir el motivo o las observaciones al rechazar una "
            + "constancia.";
    public static final String ERROR_ABRIR_ARCHIVO_PDF
            = "No se pudo abrir el archivo PDF seleccionado.";
    public static final String SIN_CALIFICACIONES_PARA_GUARDAR
            = "No hay calificaciones capturadas para guardar en este curso.";
    public static final String CALIFICACIONES_GUARDADAS_EXITO
            = "Las calificaciones capturadas se guardaron correctamente.";
    public static final String ERROR_CARGAR_INSCRIPCIONES
            = "Error al cargar los estudiantes inscritos en el curso.";
    public static final String CAMPOS_OBLIGATORIOS_REPORTE
            = "Debe seleccionar el tipo de reporte y el rango de fechas.";
    public static final String FECHAS_REPORTE_INVALIDAS
            = "La fecha de fin debe ser igual o posterior a la fecha de inicio.";
    public static final String SIN_DATOS_REPORTE
            = "Primero genere la vista previa del reporte antes de exportar.";
    public static final String ERROR_EXPORTAR_PDF
            = "No se pudo generar o exportar el archivo PDF.";
    public static final String GUARDIA_NO_CONCLUIDA_PARA_ESTATUS = "No es posible marcar "
            + "una guardia clínica como Completada o Inasistencia antes de que llegue su "
            + "fecha y hora de término.";
    
    public static final String NOMBRE_CURSO_INVALIDO = "El nombre del curso debe incluir "
            + "caracteres alfabéticos descriptivos y no únicamente números.";

    public static final String DIAS_CURSO_OBLIGATORIOS = "Debe seleccionar al menos un día "
            + "de la semana para impartir el curso.";

    public static final String RANGO_HORA_CURSO_INVALIDO = "La hora de fin del curso debe "
            + "ser posterior a la hora de inicio.";

    public static final String CURSO_EMPALME_HORARIO = "El horario seleccionado se empalma "
            + "con otro curso activo registrado en el mismo periodo escolar.";
    public static final String PLACEHOLDER_TABLA_HORARIOS =
            "Agregue uno o más días y horarios para el curso.";
    public static final String MENSAJE_SELECCIONAR_BLOQUE =
            "Seleccione un día, hora de inicio y hora de fin antes de agregar.";
    public static final String MENSAJE_BLOQUE_EMPALMADO =
            "El horario que intenta agregar se empalma con otro bloque ya añadido en el mismo día.";
    public static final String MENSAJE_SELECCIONAR_FILA_QUITAR =
            "Seleccione un bloque de la tabla para quitarlo.";
    
    public static final String SIN_HORARIOS_REGISTRADOS = "No cuentas con horarios "
            + "clínicos regulares ni cursos inscritos registrados actualmente.";
    
    public static final String SIN_TUTORES_DISPONIBLES = "No hay tutores con cupo disponible para asignar.";
    
    public static final String CONSTANCIA_DUPLICADA_INSCRIPCION = "Ya exise una constancia "
            + "pendiente o aprobada registrada para este curso.";
    
    public static final String SIN_CURSOS_PARA_CONSTANCIA = "No cuentas con cursos aprobados "
            + "y calificados disponibles para subir una constanicia";
}
