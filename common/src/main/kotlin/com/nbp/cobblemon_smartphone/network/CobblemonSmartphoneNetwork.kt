package com.nbp.cobblemon_smartphone.network

import com.cobblemon.mod.common.api.net.ClientNetworkPacketHandler
import com.cobblemon.mod.common.api.net.NetworkPacket
import com.cobblemon.mod.common.api.net.ServerNetworkPacketHandler
import com.nbp.cobblemon_smartphone.CobblemonSmartphone
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import com.nbp.cobblemon_smartphone.network.handler.CallActionHandler
import com.nbp.cobblemon_smartphone.network.handler.CallOfflineHandler
import com.nbp.cobblemon_smartphone.network.handler.CallStateHandler
import com.nbp.cobblemon_smartphone.network.handler.CreatePostHandler
import com.nbp.cobblemon_smartphone.network.handler.DeletePostHandler
import com.nbp.cobblemon_smartphone.network.handler.ExecuteDatapackActionHandler
import com.nbp.cobblemon_smartphone.network.handler.ExecuteDatapackScreenActionHandler
import com.nbp.cobblemon_smartphone.network.handler.FeedPageHandler
import com.nbp.cobblemon_smartphone.network.handler.HealPokemonHandler
import com.nbp.cobblemon_smartphone.network.handler.LikePostHandler
import com.nbp.cobblemon_smartphone.network.handler.MarkThreadReadHandler
import com.nbp.cobblemon_smartphone.network.handler.NewDmHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestFeedPageHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestThreadListHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestThreadPageHandler
import com.nbp.cobblemon_smartphone.network.handler.SendDmHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncThemeHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncUnreadHandler
import com.nbp.cobblemon_smartphone.network.handler.ThreadListHandler
import com.nbp.cobblemon_smartphone.network.handler.ThreadPageHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenCobblenavFishingnavHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenCobblenavPokenavHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenCobbledollarsShopHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenCraftingTableHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenPatchouliBookHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenPCHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenPokedexHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenRctTrainerCardHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenRctTrainerCardScreenHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenAE2TerminalHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenAE2CraftingTerminalHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenRefinedStorageGridHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenTomsStorageTerminalHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenWaystonesWarpStoneHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestBiomeListHandler
import com.nbp.cobblemon_smartphone.network.handler.BiomeListResponseHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestGpsSearchHandler
import com.nbp.cobblemon_smartphone.network.handler.GpsSearchProgressHandler
import com.nbp.cobblemon_smartphone.network.handler.GpsSearchResultHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestStructureListHandler
import com.nbp.cobblemon_smartphone.network.handler.StructureListResponseHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestStructureSearchHandler
import com.nbp.cobblemon_smartphone.network.handler.StructureSearchResultHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestSpeciesDetailHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestSpeciesListHandler
import com.nbp.cobblemon_smartphone.network.handler.SpeciesListResponseHandler
import com.nbp.cobblemon_smartphone.network.handler.SaveActionOrderHandler
import com.nbp.cobblemon_smartphone.network.handler.SaveHiddenActionsHandler
import com.nbp.cobblemon_smartphone.network.handler.SaveQuickActionsHandler
import com.nbp.cobblemon_smartphone.network.handler.SaveThemeHandler
import com.nbp.cobblemon_smartphone.network.handler.MutePlayerHandler
import com.nbp.cobblemon_smartphone.network.handler.SaveSocialMuteHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncMutedPlayersHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncSocialMuteHandler
import com.nbp.cobblemon_smartphone.network.handler.SpeciesDetailResponseHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncActionOrderHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncDatapackActionsHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncDatapackScreenDataHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncDatapackScreensHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncEnergyConfigHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenDatapackScreenHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestDatapackScreenDataHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncHiddenActionsHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncQuickActionsHandler
import com.nbp.cobblemon_smartphone.network.handler.SocialCapabilitiesHandler
import com.nbp.cobblemon_smartphone.network.handler.SocialMutationResultHandler
import com.nbp.cobblemon_smartphone.network.handler.FeedPostUpdateHandler
import com.nbp.cobblemon_smartphone.network.handler.ThreadSummaryUpdateHandler
import com.nbp.cobblemon_smartphone.network.handler.UploadSocialPhotoHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestSocialPhotoHandler
import com.nbp.cobblemon_smartphone.network.handler.SocialPhotoUploadResultHandler
import com.nbp.cobblemon_smartphone.network.handler.SocialPhotoChunkHandler
import com.nbp.cobblemon_smartphone.network.handler.AddCommentHandler
import com.nbp.cobblemon_smartphone.network.handler.DeleteCommentHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestCommentsHandler
import com.nbp.cobblemon_smartphone.network.handler.CommentsListHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestProfileHandler
import com.nbp.cobblemon_smartphone.network.handler.PinPostHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestProfileListHandler
import com.nbp.cobblemon_smartphone.network.handler.ProfileListResponseHandler
import com.nbp.cobblemon_smartphone.network.handler.UpdateProfileHandler
import com.nbp.cobblemon_smartphone.network.handler.ToggleFollowHandler
import com.nbp.cobblemon_smartphone.network.handler.ProfileResponseHandler
import com.nbp.cobblemon_smartphone.network.handler.RequestNotificationsHandler
import com.nbp.cobblemon_smartphone.network.handler.MarkNotificationReadHandler
import com.nbp.cobblemon_smartphone.network.handler.NotificationListHandler
import com.nbp.cobblemon_smartphone.network.handler.PushNotificationHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenGpsScreenHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenStructureCompassScreenHandler
import com.nbp.cobblemon_smartphone.network.handler.OpenPokeInfoScreenHandler
import com.nbp.cobblemon_smartphone.network.handler.server.OpenEnderChestHandler
import com.nbp.cobblemon_smartphone.network.packet.CallActionPacket
import com.nbp.cobblemon_smartphone.network.packet.CallOfflinePacket
import com.nbp.cobblemon_smartphone.network.packet.CallStatePacket
import com.nbp.cobblemon_smartphone.network.packet.CreatePostPacket
import com.nbp.cobblemon_smartphone.network.packet.DeletePostPacket
import com.nbp.cobblemon_smartphone.network.packet.ExecuteDatapackActionPacket
import com.nbp.cobblemon_smartphone.network.packet.ExecuteDatapackScreenActionPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenDatapackScreenPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestDatapackScreenDataPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncDatapackScreenDataPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncDatapackScreensPacket
import com.nbp.cobblemon_smartphone.network.packet.FeedPagePacket
import com.nbp.cobblemon_smartphone.network.packet.HealPokemonPacket
import com.nbp.cobblemon_smartphone.network.packet.LikePostPacket
import com.nbp.cobblemon_smartphone.network.packet.MarkThreadReadPacket
import com.nbp.cobblemon_smartphone.network.packet.NewDmPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestFeedPagePacket
import com.nbp.cobblemon_smartphone.network.packet.RequestThreadListPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestThreadPagePacket
import com.nbp.cobblemon_smartphone.network.packet.SendDmPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncUnreadPacket
import com.nbp.cobblemon_smartphone.network.packet.ThreadListPacket
import com.nbp.cobblemon_smartphone.network.packet.ThreadPagePacket
import com.nbp.cobblemon_smartphone.network.packet.OpenCobblenavFishingnavPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenCobblenavPokenavPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenCobbledollarsShopPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenCraftingTablePacket
import com.nbp.cobblemon_smartphone.network.packet.OpenPatchouliBookPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenEnderChestPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenPCPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenPokedexPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenRctTrainerCardPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenRctTrainerCardScreenPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenAE2TerminalPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenAE2CraftingTerminalPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenRefinedStorageGridPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenTomsStorageTerminalPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenWaystonesWarpStonePacket
import com.nbp.cobblemon_smartphone.network.packet.RequestBiomeListPacket
import com.nbp.cobblemon_smartphone.network.packet.BiomeListResponsePacket
import com.nbp.cobblemon_smartphone.network.packet.RequestGpsSearchPacket
import com.nbp.cobblemon_smartphone.network.packet.GpsSearchProgressPacket
import com.nbp.cobblemon_smartphone.network.packet.GpsSearchResultPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestStructureListPacket
import com.nbp.cobblemon_smartphone.network.packet.StructureListResponsePacket
import com.nbp.cobblemon_smartphone.network.packet.RequestStructureSearchPacket
import com.nbp.cobblemon_smartphone.network.packet.StructureSearchResultPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestSpeciesDetailPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestSpeciesListPacket
import com.nbp.cobblemon_smartphone.network.packet.SaveActionOrderPacket
import com.nbp.cobblemon_smartphone.network.packet.SaveHiddenActionsPacket
import com.nbp.cobblemon_smartphone.network.packet.SaveQuickActionsPacket
import com.nbp.cobblemon_smartphone.network.packet.SaveThemePacket
import com.nbp.cobblemon_smartphone.network.packet.MutePlayerPacket
import com.nbp.cobblemon_smartphone.network.packet.SaveSocialMutePacket
import com.nbp.cobblemon_smartphone.network.packet.SyncMutedPlayersPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncSocialMutePacket
import com.nbp.cobblemon_smartphone.network.packet.SyncThemePacket
import com.nbp.cobblemon_smartphone.network.packet.SpeciesDetailResponsePacket
import com.nbp.cobblemon_smartphone.network.packet.SpeciesListResponsePacket
import com.nbp.cobblemon_smartphone.network.packet.SyncActionOrderPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncDatapackActionsPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncEnergyConfigPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncHiddenActionsPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncQuickActionsPacket
import com.nbp.cobblemon_smartphone.network.packet.SocialCapabilitiesPacket
import com.nbp.cobblemon_smartphone.network.packet.SocialMutationResultPacket
import com.nbp.cobblemon_smartphone.network.packet.FeedPostUpdatePacket
import com.nbp.cobblemon_smartphone.network.packet.ThreadSummaryUpdatePacket
import com.nbp.cobblemon_smartphone.network.packet.UploadSocialPhotoPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestSocialPhotoPacket
import com.nbp.cobblemon_smartphone.network.packet.SocialPhotoUploadResultPacket
import com.nbp.cobblemon_smartphone.network.packet.SocialPhotoChunkPacket
import com.nbp.cobblemon_smartphone.network.packet.AddCommentPacket
import com.nbp.cobblemon_smartphone.network.packet.DeleteCommentPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestCommentsPacket
import com.nbp.cobblemon_smartphone.network.packet.CommentsListPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestProfilePacket
import com.nbp.cobblemon_smartphone.network.packet.ProfileResponsePacket
import com.nbp.cobblemon_smartphone.network.packet.UpdateProfilePacket
import com.nbp.cobblemon_smartphone.network.packet.ToggleFollowPacket
import com.nbp.cobblemon_smartphone.network.packet.PinPostPacket
import com.nbp.cobblemon_smartphone.network.packet.RequestProfileListPacket
import com.nbp.cobblemon_smartphone.network.packet.ProfileListResponsePacket
import com.nbp.cobblemon_smartphone.network.packet.RequestNotificationsPacket
import com.nbp.cobblemon_smartphone.network.packet.NotificationListPacket
import com.nbp.cobblemon_smartphone.network.packet.PushNotificationPacket
import com.nbp.cobblemon_smartphone.network.packet.MarkNotificationReadPacket
import com.nbp.cobblemon_smartphone.network.packet.ChallengeBattlePacket
import com.nbp.cobblemon_smartphone.network.packet.ChallengeTradePacket
import com.nbp.cobblemon_smartphone.network.packet.VotePollPacket
import com.nbp.cobblemon_smartphone.network.packet.ReportContentPacket
import com.nbp.cobblemon_smartphone.network.handler.ChallengeBattleHandler
import com.nbp.cobblemon_smartphone.network.handler.ChallengeTradeHandler
import com.nbp.cobblemon_smartphone.network.handler.VotePollHandler
import com.nbp.cobblemon_smartphone.network.handler.ReportContentHandler
import com.nbp.cobblemon_smartphone.network.packet.OpenGpsScreenPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenStructureCompassScreenPacket
import com.nbp.cobblemon_smartphone.network.packet.OpenPokeInfoScreenPacket
import com.nbp.cobblemon_smartphone.network.packet.SetSmartphoneOpenStatePacket
import com.nbp.cobblemon_smartphone.network.packet.SyncRotomEquipStatePacket
import com.nbp.cobblemon_smartphone.network.packet.SyncRotomSocialSessionPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncSmartphoneOpenStatePacket
import com.nbp.cobblemon_smartphone.network.packet.SaveRotomRadarPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncRotomRadarPacket
import com.nbp.cobblemon_smartphone.network.packet.RotomAlertPacket
import com.nbp.cobblemon_smartphone.network.packet.SetRotomScanPriorityPacket
import com.nbp.cobblemon_smartphone.network.packet.CloseRotomDialoguePacket
import com.nbp.cobblemon_smartphone.network.handler.CloseRotomDialogueHandler
import com.nbp.cobblemon_smartphone.network.packet.FuseRotomPacket
import com.nbp.cobblemon_smartphone.network.packet.DefuseRotomPacket
import com.nbp.cobblemon_smartphone.network.handler.FuseRotomHandler
import com.nbp.cobblemon_smartphone.network.handler.DefuseRotomHandler
import com.nbp.cobblemon_smartphone.network.packet.SyncRotomScanPacket
import com.nbp.cobblemon_smartphone.network.packet.RotomScanCompletePacket
import com.nbp.cobblemon_smartphone.network.packet.SyncRotomConfigPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncRotomDialogueClosePacket
import com.nbp.cobblemon_smartphone.network.packet.RotomDroneStatePacket
import com.nbp.cobblemon_smartphone.network.packet.SyncRotomDroneStatePacket
import com.nbp.cobblemon_smartphone.network.handler.RotomDroneStateHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncRotomDroneStateHandler
import com.nbp.cobblemon_smartphone.network.handler.SetSmartphoneOpenStateHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncRotomEquipStateHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncRotomSocialSessionHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncSmartphoneOpenStateHandler
import com.nbp.cobblemon_smartphone.network.handler.SaveRotomRadarHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncRotomRadarHandler
import com.nbp.cobblemon_smartphone.network.handler.RotomAlertHandler
import com.nbp.cobblemon_smartphone.network.handler.SetRotomScanPriorityHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncRotomScanHandler
import com.nbp.cobblemon_smartphone.network.handler.RotomScanCompleteHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncRotomConfigHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncRotomDialogueCloseHandler
import com.nbp.cobblemon_smartphone.network.packet.SaveSkinPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncSmartphoneSkinsPacket
import com.nbp.cobblemon_smartphone.network.handler.SaveSkinHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncSmartphoneSkinsHandler
import com.nbp.cobblemon_smartphone.network.packet.InstallUpgradePacket
import com.nbp.cobblemon_smartphone.network.packet.InstallUpgradeResultPacket
import com.nbp.cobblemon_smartphone.network.handler.InstallUpgradeHandler
import com.nbp.cobblemon_smartphone.network.handler.InstallUpgradeResultHandler
import com.nbp.cobblemon_smartphone.network.packet.SyncNotesPacket
import com.nbp.cobblemon_smartphone.network.packet.SaveNotesPacket
import com.nbp.cobblemon_smartphone.network.handler.SyncNotesHandler
import com.nbp.cobblemon_smartphone.network.handler.SaveNotesHandler
import com.nbp.cobblemon_smartphone.network.packet.SyncPersonalCalendarPacket
import com.nbp.cobblemon_smartphone.network.packet.SyncServerCalendarPacket
import com.nbp.cobblemon_smartphone.network.packet.SavePersonalCalendarPacket
import com.nbp.cobblemon_smartphone.network.packet.UpsertServerCalendarEventPacket
import com.nbp.cobblemon_smartphone.network.packet.DeleteServerCalendarEventPacket
import com.nbp.cobblemon_smartphone.network.handler.SyncPersonalCalendarHandler
import com.nbp.cobblemon_smartphone.network.handler.SyncServerCalendarHandler
import com.nbp.cobblemon_smartphone.network.handler.SavePersonalCalendarHandler
import com.nbp.cobblemon_smartphone.network.handler.UpsertServerCalendarEventHandler
import com.nbp.cobblemon_smartphone.network.handler.DeleteServerCalendarEventHandler

object CobblemonSmartphoneNetwork {
    val s2cPayloads = generateS2CPacketInfoList()
    val c2sPayloads = generateC2SPacketInfoList()

    fun registerClientBound() = s2cPayloads.forEach { it() }

    fun registerServerBound() = c2sPayloads.forEach { it() }

    private inline fun <reified T : NetworkPacket<T>> clientPacketRegistration(
        identifier: ResourceLocation,
        noinline decoder: (FriendlyByteBuf) -> T,
        handler: ClientNetworkPacketHandler<T>
    ): () -> Unit = {
        CobblemonSmartphone.implementation.networkManager.createClientBound(
            identifier,
            T::class,
            { packet, buffer -> packet.encode(buffer) },
            decoder,
            handler
        )
    }

    private inline fun <reified T : NetworkPacket<T>> serverPacketRegistration(
        identifier: ResourceLocation,
        noinline decoder: (FriendlyByteBuf) -> T,
        handler: ServerNetworkPacketHandler<T>
    ): () -> Unit = {
        CobblemonSmartphone.implementation.networkManager.createServerBound(
            identifier,
            T::class,
            { packet, buffer -> packet.encode(buffer) },
            decoder,
            handler
        )
    }

    private fun generateS2CPacketInfoList(): List<() -> Unit> {
        val list = mutableListOf<() -> Unit>()

        list.add(
            clientPacketRegistration(
                SyncDatapackActionsPacket.ID,
                SyncDatapackActionsPacket::decode,
                SyncDatapackActionsHandler
            )
        )
        list.add(clientPacketRegistration(SyncSmartphoneOpenStatePacket.ID, SyncSmartphoneOpenStatePacket::decode, SyncSmartphoneOpenStateHandler))
        list.add(clientPacketRegistration(SyncRotomEquipStatePacket.ID, SyncRotomEquipStatePacket::decode, SyncRotomEquipStateHandler))
        list.add(clientPacketRegistration(SyncRotomSocialSessionPacket.ID, SyncRotomSocialSessionPacket::decode, SyncRotomSocialSessionHandler))
        list.add(clientPacketRegistration(SyncActionOrderPacket.ID, SyncActionOrderPacket::decode, SyncActionOrderHandler))
        list.add(
            clientPacketRegistration(
                SyncHiddenActionsPacket.ID,
                SyncHiddenActionsPacket::decode,
                SyncHiddenActionsHandler
            )
        )
        list.add(
            clientPacketRegistration(
                SpeciesDetailResponsePacket.ID,
                SpeciesDetailResponsePacket::decode,
                SpeciesDetailResponseHandler
            )
        )
        list.add(clientPacketRegistration(SpeciesListResponsePacket.ID, SpeciesListResponsePacket::decode, SpeciesListResponseHandler))
        list.add(
            clientPacketRegistration(
                BiomeListResponsePacket.ID,
                BiomeListResponsePacket::decode,
                BiomeListResponseHandler
            )
        )
        list.add(
            clientPacketRegistration(
                GpsSearchResultPacket.ID,
                GpsSearchResultPacket::decode,
                GpsSearchResultHandler
            )
        )
        list.add(
            clientPacketRegistration(
                GpsSearchProgressPacket.ID,
                GpsSearchProgressPacket::decode,
                GpsSearchProgressHandler
            )
        )
        list.add(
            clientPacketRegistration(
                StructureListResponsePacket.ID,
                StructureListResponsePacket::decode,
                StructureListResponseHandler
            )
        )
        list.add(
            clientPacketRegistration(
                StructureSearchResultPacket.ID,
                StructureSearchResultPacket::decode,
                StructureSearchResultHandler
            )
        )
        list.add(
            clientPacketRegistration(
                SyncQuickActionsPacket.ID,
                SyncQuickActionsPacket::decode,
                SyncQuickActionsHandler
            )
        )
        list.add(clientPacketRegistration(FeedPagePacket.ID, FeedPagePacket::decode, FeedPageHandler))
        list.add(clientPacketRegistration(ThreadListPacket.ID, ThreadListPacket::decode, ThreadListHandler))
        list.add(clientPacketRegistration(ThreadPagePacket.ID, ThreadPagePacket::decode, ThreadPageHandler))
        list.add(clientPacketRegistration(NewDmPacket.ID, NewDmPacket::decode, NewDmHandler))
        list.add(clientPacketRegistration(SyncUnreadPacket.ID, SyncUnreadPacket::decode, SyncUnreadHandler))
        list.add(
            clientPacketRegistration(
                OpenRctTrainerCardScreenPacket.ID,
                OpenRctTrainerCardScreenPacket::decode,
                OpenRctTrainerCardScreenHandler
            )
        )
        list.add(clientPacketRegistration(CallStatePacket.ID, CallStatePacket::decode, CallStateHandler))
        list.add(clientPacketRegistration(CallOfflinePacket.ID, CallOfflinePacket::decode, CallOfflineHandler))
        list.add(clientPacketRegistration(CommentsListPacket.ID, CommentsListPacket::decode, CommentsListHandler))
        list.add(clientPacketRegistration(ProfileResponsePacket.ID, ProfileResponsePacket::decode, ProfileResponseHandler))
        list.add(clientPacketRegistration(ProfileListResponsePacket.ID, ProfileListResponsePacket::decode, ProfileListResponseHandler))
        list.add(clientPacketRegistration(NotificationListPacket.ID, NotificationListPacket::decode, NotificationListHandler))
        list.add(clientPacketRegistration(PushNotificationPacket.ID, PushNotificationPacket::decode, PushNotificationHandler))
        list.add(clientPacketRegistration(SocialCapabilitiesPacket.ID, SocialCapabilitiesPacket::decode, SocialCapabilitiesHandler))
        list.add(clientPacketRegistration(SocialMutationResultPacket.ID, SocialMutationResultPacket::decode, SocialMutationResultHandler))
        list.add(clientPacketRegistration(FeedPostUpdatePacket.ID, FeedPostUpdatePacket::decode, FeedPostUpdateHandler))
        list.add(clientPacketRegistration(ThreadSummaryUpdatePacket.ID, ThreadSummaryUpdatePacket::decode, ThreadSummaryUpdateHandler))
        list.add(clientPacketRegistration(SocialPhotoUploadResultPacket.ID, SocialPhotoUploadResultPacket::decode, SocialPhotoUploadResultHandler))
        list.add(clientPacketRegistration(SocialPhotoChunkPacket.ID, SocialPhotoChunkPacket::decode, SocialPhotoChunkHandler))
        list.add(clientPacketRegistration(SyncSocialMutePacket.ID, SyncSocialMutePacket::decode, SyncSocialMuteHandler))
        list.add(clientPacketRegistration(SyncThemePacket.ID, SyncThemePacket::decode, SyncThemeHandler))
        list.add(clientPacketRegistration(SyncEnergyConfigPacket.ID, SyncEnergyConfigPacket::decode, SyncEnergyConfigHandler))
        list.add(
            clientPacketRegistration(
                SyncMutedPlayersPacket.ID,
                SyncMutedPlayersPacket::decode,
                SyncMutedPlayersHandler
            )
        )
        list.add(clientPacketRegistration(OpenGpsScreenPacket.ID, OpenGpsScreenPacket::decode, OpenGpsScreenHandler))
        list.add(clientPacketRegistration(OpenStructureCompassScreenPacket.ID, OpenStructureCompassScreenPacket::decode, OpenStructureCompassScreenHandler))
        list.add(clientPacketRegistration(OpenPokeInfoScreenPacket.ID, OpenPokeInfoScreenPacket::decode, OpenPokeInfoScreenHandler))
        list.add(clientPacketRegistration(SyncRotomRadarPacket.ID, SyncRotomRadarPacket::decode, SyncRotomRadarHandler))
        list.add(clientPacketRegistration(RotomAlertPacket.ID, RotomAlertPacket::decode, RotomAlertHandler))
        list.add(clientPacketRegistration(SyncRotomScanPacket.ID, SyncRotomScanPacket::decode, SyncRotomScanHandler))
        list.add(clientPacketRegistration(RotomScanCompletePacket.ID, RotomScanCompletePacket::decode, RotomScanCompleteHandler))
        list.add(clientPacketRegistration(SyncRotomConfigPacket.ID, SyncRotomConfigPacket::decode, SyncRotomConfigHandler))
        list.add(clientPacketRegistration(SyncRotomDialogueClosePacket.ID, SyncRotomDialogueClosePacket::decode, SyncRotomDialogueCloseHandler))
        list.add(clientPacketRegistration(SyncRotomDroneStatePacket.ID, SyncRotomDroneStatePacket::decode, SyncRotomDroneStateHandler))
        list.add(clientPacketRegistration(SyncSmartphoneSkinsPacket.ID, SyncSmartphoneSkinsPacket::decode, SyncSmartphoneSkinsHandler))
        list.add(clientPacketRegistration(SyncDatapackScreensPacket.ID, SyncDatapackScreensPacket::decode, SyncDatapackScreensHandler))
        list.add(clientPacketRegistration(SyncDatapackScreenDataPacket.ID, SyncDatapackScreenDataPacket::decode, SyncDatapackScreenDataHandler))
        list.add(clientPacketRegistration(OpenDatapackScreenPacket.ID, OpenDatapackScreenPacket::decode, OpenDatapackScreenHandler))
        list.add(clientPacketRegistration(InstallUpgradeResultPacket.ID, InstallUpgradeResultPacket::decode, InstallUpgradeResultHandler))
        list.add(clientPacketRegistration(SyncNotesPacket.ID, SyncNotesPacket::decode, SyncNotesHandler))
        list.add(clientPacketRegistration(SyncPersonalCalendarPacket.ID, SyncPersonalCalendarPacket::decode, SyncPersonalCalendarHandler))
        list.add(clientPacketRegistration(SyncServerCalendarPacket.ID, SyncServerCalendarPacket::decode, SyncServerCalendarHandler))

        return list
    }

    private fun generateC2SPacketInfoList(): List<() -> Unit> {
        val list = mutableListOf<() -> Unit>()

        list.add(serverPacketRegistration(HealPokemonPacket.ID, HealPokemonPacket::decode, HealPokemonHandler))
        list.add(serverPacketRegistration(OpenPCPacket.ID, OpenPCPacket::decode, OpenPCHandler))
        list.add(serverPacketRegistration(OpenEnderChestPacket.ID, OpenEnderChestPacket::decode, OpenEnderChestHandler))
        list.add(
            serverPacketRegistration(
                OpenCobblenavPokenavPacket.ID,
                OpenCobblenavPokenavPacket::decode,
                OpenCobblenavPokenavHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenCobblenavFishingnavPacket.ID,
                OpenCobblenavFishingnavPacket::decode,
                OpenCobblenavFishingnavHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenCobbledollarsShopPacket.ID,
                OpenCobbledollarsShopPacket::decode,
                OpenCobbledollarsShopHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenWaystonesWarpStonePacket.ID,
                OpenWaystonesWarpStonePacket::decode,
                OpenWaystonesWarpStoneHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenTomsStorageTerminalPacket.ID,
                OpenTomsStorageTerminalPacket::decode,
                OpenTomsStorageTerminalHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenRefinedStorageGridPacket.ID,
                OpenRefinedStorageGridPacket::decode,
                OpenRefinedStorageGridHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenAE2TerminalPacket.ID,
                OpenAE2TerminalPacket::decode,
                OpenAE2TerminalHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenAE2CraftingTerminalPacket.ID,
                OpenAE2CraftingTerminalPacket::decode,
                OpenAE2CraftingTerminalHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenRctTrainerCardPacket.ID,
                OpenRctTrainerCardPacket::decode,
                OpenRctTrainerCardHandler
            )
        )
        list.add(serverPacketRegistration(OpenPokedexPacket.ID, OpenPokedexPacket::decode, OpenPokedexHandler))
        list.add(
            serverPacketRegistration(
                OpenPatchouliBookPacket.ID,
                OpenPatchouliBookPacket::decode,
                OpenPatchouliBookHandler
            )
        )
        list.add(
            serverPacketRegistration(
                ExecuteDatapackActionPacket.ID,
                ExecuteDatapackActionPacket::decode,
                ExecuteDatapackActionHandler
            )
        )
        list.add(serverPacketRegistration(SaveActionOrderPacket.ID, SaveActionOrderPacket::decode, SaveActionOrderHandler))
        list.add(serverPacketRegistration(SaveThemePacket.ID, SaveThemePacket::decode, SaveThemeHandler))
        list.add(
            serverPacketRegistration(
                SaveHiddenActionsPacket.ID,
                SaveHiddenActionsPacket::decode,
                SaveHiddenActionsHandler
            )
        )
        list.add(
            serverPacketRegistration(
                OpenCraftingTablePacket.ID,
                OpenCraftingTablePacket::decode,
                OpenCraftingTableHandler
            )
        )
        list.add(
            serverPacketRegistration(
                RequestSpeciesDetailPacket.ID,
                RequestSpeciesDetailPacket::decode,
                RequestSpeciesDetailHandler
            )
        )
        list.add(serverPacketRegistration(RequestSpeciesListPacket.ID, RequestSpeciesListPacket::decode, RequestSpeciesListHandler))
        list.add(
            serverPacketRegistration(
                RequestBiomeListPacket.ID,
                RequestBiomeListPacket::decode,
                RequestBiomeListHandler
            )
        )
        list.add(
            serverPacketRegistration(
                RequestGpsSearchPacket.ID,
                RequestGpsSearchPacket::decode,
                RequestGpsSearchHandler
            )
        )
        list.add(
            serverPacketRegistration(
                RequestStructureListPacket.ID,
                RequestStructureListPacket::decode,
                RequestStructureListHandler
            )
        )
        list.add(
            serverPacketRegistration(
                RequestStructureSearchPacket.ID,
                RequestStructureSearchPacket::decode,
                RequestStructureSearchHandler
            )
        )
        list.add(
            serverPacketRegistration(
                SaveQuickActionsPacket.ID,
                SaveQuickActionsPacket::decode,
                SaveQuickActionsHandler
            )
        )
        list.add(
            serverPacketRegistration(
                RequestFeedPagePacket.ID,
                RequestFeedPagePacket::decode,
                RequestFeedPageHandler
            )
        )
        list.add(serverPacketRegistration(CreatePostPacket.ID, CreatePostPacket::decode, CreatePostHandler))
        list.add(serverPacketRegistration(UploadSocialPhotoPacket.ID, UploadSocialPhotoPacket::decode, UploadSocialPhotoHandler))
        list.add(serverPacketRegistration(RequestSocialPhotoPacket.ID, RequestSocialPhotoPacket::decode, RequestSocialPhotoHandler))
        list.add(serverPacketRegistration(LikePostPacket.ID, LikePostPacket::decode, LikePostHandler))
        list.add(serverPacketRegistration(DeletePostPacket.ID, DeletePostPacket::decode, DeletePostHandler))
        list.add(serverPacketRegistration(AddCommentPacket.ID, AddCommentPacket::decode, AddCommentHandler))
        list.add(serverPacketRegistration(DeleteCommentPacket.ID, DeleteCommentPacket::decode, DeleteCommentHandler))
        list.add(serverPacketRegistration(RequestCommentsPacket.ID, RequestCommentsPacket::decode, RequestCommentsHandler))
        list.add(serverPacketRegistration(RequestProfilePacket.ID, RequestProfilePacket::decode, RequestProfileHandler))
        list.add(serverPacketRegistration(UpdateProfilePacket.ID, UpdateProfilePacket::decode, UpdateProfileHandler))
        list.add(serverPacketRegistration(ToggleFollowPacket.ID, ToggleFollowPacket::decode, ToggleFollowHandler))
        list.add(serverPacketRegistration(PinPostPacket.ID, PinPostPacket::decode, PinPostHandler))
        list.add(serverPacketRegistration(RequestProfileListPacket.ID, RequestProfileListPacket::decode, RequestProfileListHandler))
        list.add(serverPacketRegistration(RequestNotificationsPacket.ID, RequestNotificationsPacket::decode, RequestNotificationsHandler))
        list.add(serverPacketRegistration(MarkNotificationReadPacket.ID, MarkNotificationReadPacket::decode, MarkNotificationReadHandler))
        list.add(
            serverPacketRegistration(
                RequestThreadListPacket.ID,
                RequestThreadListPacket::decode,
                RequestThreadListHandler
            )
        )
        list.add(
            serverPacketRegistration(
                RequestThreadPagePacket.ID,
                RequestThreadPagePacket::decode,
                RequestThreadPageHandler
            )
        )
        list.add(serverPacketRegistration(SendDmPacket.ID, SendDmPacket::decode, SendDmHandler))
        list.add(
            serverPacketRegistration(
                MarkThreadReadPacket.ID,
                MarkThreadReadPacket::decode,
                MarkThreadReadHandler
            )
        )
        list.add(serverPacketRegistration(CallActionPacket.ID, CallActionPacket::decode, CallActionHandler))
        list.add(serverPacketRegistration(SaveSocialMutePacket.ID, SaveSocialMutePacket::decode, SaveSocialMuteHandler))
        list.add(serverPacketRegistration(MutePlayerPacket.ID, MutePlayerPacket::decode, MutePlayerHandler))
        list.add(serverPacketRegistration(ChallengeBattlePacket.ID, ChallengeBattlePacket::decode, ChallengeBattleHandler))
        list.add(serverPacketRegistration(ChallengeTradePacket.ID, ChallengeTradePacket::decode, ChallengeTradeHandler))
        list.add(serverPacketRegistration(VotePollPacket.ID, VotePollPacket::decode, VotePollHandler))
        list.add(serverPacketRegistration(ReportContentPacket.ID, ReportContentPacket::decode, ReportContentHandler))
        list.add(serverPacketRegistration(SetSmartphoneOpenStatePacket.ID, SetSmartphoneOpenStatePacket::decode, SetSmartphoneOpenStateHandler))
        list.add(serverPacketRegistration(SaveRotomRadarPacket.ID, SaveRotomRadarPacket::decode, SaveRotomRadarHandler))
        list.add(serverPacketRegistration(SetRotomScanPriorityPacket.ID, SetRotomScanPriorityPacket::decode, SetRotomScanPriorityHandler))
        list.add(serverPacketRegistration(CloseRotomDialoguePacket.ID, CloseRotomDialoguePacket::decode, CloseRotomDialogueHandler))
        list.add(serverPacketRegistration(FuseRotomPacket.ID, FuseRotomPacket::decode, FuseRotomHandler))
        list.add(serverPacketRegistration(DefuseRotomPacket.ID, DefuseRotomPacket::decode, DefuseRotomHandler))
        list.add(serverPacketRegistration(RotomDroneStatePacket.ID, RotomDroneStatePacket::decode, RotomDroneStateHandler))
        list.add(serverPacketRegistration(SaveSkinPacket.ID, SaveSkinPacket::decode, SaveSkinHandler))
        list.add(serverPacketRegistration(RequestDatapackScreenDataPacket.ID, RequestDatapackScreenDataPacket::decode, RequestDatapackScreenDataHandler))
        list.add(serverPacketRegistration(ExecuteDatapackScreenActionPacket.ID, ExecuteDatapackScreenActionPacket::decode, ExecuteDatapackScreenActionHandler))
        list.add(serverPacketRegistration(InstallUpgradePacket.ID, InstallUpgradePacket::decode, InstallUpgradeHandler))
        list.add(serverPacketRegistration(SaveNotesPacket.ID, SaveNotesPacket::decode, SaveNotesHandler))
        list.add(serverPacketRegistration(SavePersonalCalendarPacket.ID, SavePersonalCalendarPacket::decode, SavePersonalCalendarHandler))
        list.add(serverPacketRegistration(UpsertServerCalendarEventPacket.ID, UpsertServerCalendarEventPacket::decode, UpsertServerCalendarEventHandler))
        list.add(serverPacketRegistration(DeleteServerCalendarEventPacket.ID, DeleteServerCalendarEventPacket::decode, DeleteServerCalendarEventHandler))

        return list
    }
}
