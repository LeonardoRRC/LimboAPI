/*
 * Copyright (C) 2021 - 2025 Elytrium
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package net.elytrium.limboapi.protocol.packets.s2c;

import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.proxy.connection.MinecraftSessionHandler;
import com.velocitypowered.proxy.protocol.MinecraftPacket;
import com.velocitypowered.proxy.protocol.ProtocolUtils;
import com.velocitypowered.proxy.protocol.packet.chat.ComponentHolder;
import io.netty.buffer.ByteBuf;
import net.kyori.adventure.text.Component;

// Only supports Minecraft 1.20.3+ (protocol 765+), the only range this packet is registered for.
public class ScoreboardObjectivePacket implements MinecraftPacket {

  public static final byte CREATE = 0;
  public static final byte REMOVE = 1;
  public static final byte UPDATE = 2;

  private final String objectiveName;
  private final byte action;
  private final Component displayName;

  public ScoreboardObjectivePacket(String objectiveName, byte action, Component displayName) {
    this.objectiveName = objectiveName;
    this.action = action;
    this.displayName = displayName;
  }

  public ScoreboardObjectivePacket() {
    throw new IllegalStateException();
  }

  @Override
  public void decode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion protocolVersion) {
    throw new IllegalStateException();
  }

  @Override
  public void encode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion protocolVersion) {
    ProtocolUtils.writeString(buf, this.objectiveName);
    buf.writeByte(this.action);
    if (this.action == CREATE || this.action == UPDATE) {
      new ComponentHolder(protocolVersion, this.displayName).write(buf);
      ProtocolUtils.writeVarInt(buf, 0); // Type: integer.
      buf.writeBoolean(true); // Number format present.
      ProtocolUtils.writeVarInt(buf, 0); // Number format: blank (no number rendered next to the line).
    }
  }

  @Override
  public boolean handle(MinecraftSessionHandler handler) {
    return true;
  }

  @Override
  public String toString() {
    return "ScoreboardObjective{"
        + "objectiveName='" + this.objectiveName + '\''
        + ", action=" + this.action
        + ", displayName=" + this.displayName
        + "}";
  }
}
