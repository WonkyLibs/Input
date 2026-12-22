package com.wonkglorg.minecraft.input.request.type;

import com.wonkglorg.minecraft.input.InputManager;
import com.wonkglorg.minecraft.input.chat.parse.InputParser;
import com.wonkglorg.minecraft.input.request.ConvertableInputRequest;
import com.wonkglorg.minecraft.input.request.EventHandler;
import com.wonkglorg.minecraft.input.request.RequestType;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandSendEvent;
import org.bukkit.permissions.PermissionAttachment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CommandInputRequest<T> extends ConvertableInputRequest<T, CommandInputRequest<T>> implements EventHandler<PlayerCommandSendEvent>{
	private static final Map<UUID, PermissionAttachment> attachments = new HashMap<>();
	private final List<RequestParameter> parameters = new ArrayList<>();
	
	protected CommandInputRequest(UUID playerUuid, InputParser<T> parser, RequestParameter parameter1, RequestParameter... parameters) {
		super(playerUuid, RequestType.COMMAND, parser);
		this.parameters.add(parameter1);
		if(parameters.length != 0){
			this.parameters.addAll(Arrays.stream(parameters).toList());
		}
	}
	
	@Override
	public void request() {
		super.request();
		Player player = getPlayer();
		PermissionAttachment attachment = player.addAttachment(InputManager.getInstance().plugin());
		attachment.setPermission("wonky-lib.input.command", true);
		player.recalculatePermissions();
		player.updateCommands();
		attachments.put(playerUuid, attachment);
	}
	
	@Override
	public void handleEvent(PlayerCommandSendEvent event) {
		//unused in this context
	}
	
	@Override
	protected void cleanUp(Player player) {
		attachments.remove(playerUuid);
		player.recalculatePermissions();
		player.updateCommands();
	}
	
	public record RequestParameter(String name, List<String> completions, String value){
	
	}
}
