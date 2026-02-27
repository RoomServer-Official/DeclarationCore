package com.roomserver.war;

import com.roomserver.war.command.FukokuCommand;
import com.roomserver.war.command.TeamCommand;
import com.roomserver.war.command.WarCommand;
import com.roomserver.war.event.WarEventHandler;
import com.roomserver.war.manager.DataManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WarDeclarationMod implements ModInitializer {

	public static final String MOD_ID = "wardeclarationmod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("WarDeclarationMod 起動中...");

		// コマンド登録
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			TeamCommand.register(dispatcher);
			WarCommand.register(dispatcher);
			FukokuCommand.register(dispatcher);
		});

		// イベントハンドラー登録
		WarEventHandler.register();

		// サーバー起動時にデータ読み込み
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			DataManager.loadAll();
			LOGGER.info("WarDeclarationMod データ読み込み完了！");
		});

		// サーバー停止時にデータ保存
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			DataManager.saveAll();
			LOGGER.info("WarDeclarationMod データ保存完了！");
		});

		LOGGER.info("WarDeclarationMod 起動完了！");
	}
}