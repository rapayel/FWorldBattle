/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.traductor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.io.ObjectInputFilter;
import java.util.ArrayList;
import java.util.Collections;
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

        try (ObjectInputStream entrada =
                     new ObjectInputStream(new ByteArrayInputStream(datos))) {
            entrada.setObjectInputFilter(info -> {
                if (info.depth() > 8 || info.references() > 32
                        || info.streamBytes() > 1_048_576) {
                    return ObjectInputFilter.Status.REJECTED;
                }

                Class<?> tipo = info.serialClass();
                if (tipo == null) {
                    return ObjectInputFilter.Status.UNDECIDED;
                }
                if (tipo == String.class
                        || tipo == byte[].class
                        || tipo == Object[].class
                        || tipo == AnimatronicoDTO[].class
                        || tipo == HabilidadDTO[].class
                        || tipo == ArrayList.class
                        || tipo == Collections.emptyList().getClass()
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
                        || tipo == TipoHabilidad.class) {
                    return ObjectInputFilter.Status.ALLOWED;
                }
                return ObjectInputFilter.Status.REJECTED;
            });
            Object objeto = entrada.readObject();
            if (!(objeto instanceof IDTO dto)) {
                throw new IllegalArgumentException("El mensaje no contiene un DTO.");
            }
            return dto;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudieron deserializar los datos.", e);
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("No se encontró la clase serializada.", e);
        }
    }
}
