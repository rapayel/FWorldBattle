/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.intepretador;

import org.dtos.SeleccionarEquipoServidorDTO;
import org.dtos.RespuestaServidorDTO;
import org.dtos.ResolverSolicitudUnionServidorDTO;
import org.dtos.SolicitarUnionServidorDTO;
import org.dtos.CrearPartidaServidorDTO;
import org.dtos.SeleccionarGrupoServidorDTO;
import org.dtos.IniciarPartidaServidorDTO;
import org.dtos.ConsultarLobbyServidorDTO;
import org.dtos.MarcarListoServidorDTO;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.io.ObjectInputFilter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.dtos.*;
import org.enums.*;

/**
 *
 * @author lagar
 */
public class Serealizador {
    public static byte[] objetoABytes(IDTO objeto) {
        if (objeto == null) {
            return null;
        }

        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             ObjectOutputStream salida = new ObjectOutputStream(bytes)) {
            salida.writeObject(objeto);
            return bytes.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo serializar el objeto.", e);
        }
    }

    public static IDTO bytesAObjeto(byte[] datos) {
        if (datos == null || datos.length == 0) {
            return null;
        }

        String[] detalleRechazo = {null};
        try (ObjectInputStream entrada =
                     new ObjectInputStream(new ByteArrayInputStream(datos))) {
            entrada.setObjectInputFilter(info -> {
                if (info.depth() > 16 || info.references() > 8192
                        || info.streamBytes() > 1_048_576) {
                    detalleRechazo[0] = "Se excedio un limite de deserializacion (profundidad="
                            + info.depth() + ", referencias=" + info.references()
                            + ", bytes=" + info.streamBytes() + ").";
                    return ObjectInputFilter.Status.REJECTED;
                }

                Class<?> tipo = info.serialClass();
                if (tipo == null) {
                    return ObjectInputFilter.Status.UNDECIDED;
                }
                if (tipo == String.class
                        || tipo == byte[].class
                        || tipo == Object[].class
                        || tipo == Enum.class
                        || tipo == AnimatronicoDTO[].class
                        || tipo == HabilidadDTO[].class
                        || tipo == ArrayList.class
                        || tipo == Collections.emptyList().getClass()
                        || tipo.getName().equals("java.util.CollSer")
                        || tipo == List.of().getClass()
                        || tipo == List.of("", "").getClass()
                        || tipo == AnimatronicoDTO.class
                        || tipo == AtaqueDTO.class
                        || tipo == EfectoAnimatronicoDTO.class
                        || tipo == EquiposDTO.class
                        || tipo == EstadoLobbyDTO.class
                        || tipo == GrupoFabricaDTO.class
                        || tipo == GrupoJugadorLobbyDTO.class
                        || tipo == HabilidadDTO.class
                        || tipo == JugadorDTO.class
                        || tipo == JugadorLobbyDTO.class
                        || tipo == LobbyDTO.class
                        || tipo == ParticipanteDTO.class
                        || tipo == ResultadoAtaqueDTO.class
                        || tipo == SolicitudAnimatronicoFabricaDTO.class
                        || tipo == Equipo.class
                        || tipo == ErrorLobby.class
                        || tipo == TipoAnimatronico.class
                        || tipo == TipoHabilidad.class
                        || tipo == CrearPartidaServidorDTO.class
                        || tipo == SolicitarUnionServidorDTO.class
                        || tipo == ResolverSolicitudUnionServidorDTO.class
                        || tipo == SeleccionarEquipoServidorDTO.class
                        || tipo == SeleccionarGrupoServidorDTO.class
                        || tipo == MarcarListoServidorDTO.class
                        || tipo == IniciarPartidaServidorDTO.class
                        || tipo == ConsultarLobbyServidorDTO.class
                        || tipo == RespuestaServidorDTO.class) {
                    return ObjectInputFilter.Status.ALLOWED;
                }
                detalleRechazo[0] = "Clase no permitida en el mensaje: " + tipo.getName() + ".";
                return ObjectInputFilter.Status.REJECTED;
            });
            Object objeto = entrada.readObject();
            if (!(objeto instanceof IDTO dto)) {
                throw new IllegalArgumentException("El mensaje no contiene un DTO.");
            }
            return dto;
        } catch (IOException e) {
            String detalle = detalleRechazo[0] != null ? detalleRechazo[0] : e.getMessage();
            String mensaje = "No se pudieron deserializar los datos.";
            if (detalle != null && !detalle.isEmpty()) {
                mensaje += " " + detalle;
            }
            throw new UncheckedIOException(mensaje, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("No se encontró la clase serializada.", e);
        }
    }
}
