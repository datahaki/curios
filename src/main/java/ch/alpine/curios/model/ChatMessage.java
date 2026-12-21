// code by jph
package ch.alpine.curios.model;

import java.io.Serializable;

public record ChatMessage(Role role, String message) implements Serializable {
}
