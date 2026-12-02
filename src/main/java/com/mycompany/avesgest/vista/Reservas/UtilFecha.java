/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.avesgest.vista.Reservas;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

/**
 * Utilidades para usar un selector de fecha (JSpinner con formato dd/MM/yyyy)
 * en lugar de un campo de texto, y para convertir entre el valor del spinner
 * (java.util.Date) y LocalDate, que es lo que usa el modelo.
 *
 * Se usa un JSpinner porque Swing no trae un selector de fecha propio y asi no
 * se agregan librerias externas al proyecto.
 *
 * @author krate
 */
public final class UtilFecha {

    private UtilFecha() {
    }

    /**
     * Crea un spinner de fecha con formato dd/MM/yyyy, inicializado en la fecha
     * actual.
     *
     * @return spinner listo para agregar al formulario
     */
    public static JSpinner crearSpinnerFecha() {
        SpinnerDateModel modelo = new SpinnerDateModel();
        JSpinner spinner = new JSpinner(modelo);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        spinner.setValue(new Date());
        return spinner;
    }

    /**
     * Devuelve la fecha seleccionada en un spinner como LocalDate.
     *
     * @param spinner spinner de fecha
     * @return la fecha seleccionada
     */
    public static LocalDate leerFecha(JSpinner spinner) {
        Date valor = (Date) spinner.getValue();
        return valor.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * Carga una fecha en un spinner. Si la fecha es null, deja la actual.
     *
     * @param spinner spinner de fecha
     * @param fecha fecha a mostrar
     */
    public static void escribirFecha(JSpinner spinner, LocalDate fecha) {
        if (fecha == null) {
            return;
        }
        Date valor = Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
        spinner.setValue(valor);
    }
}
