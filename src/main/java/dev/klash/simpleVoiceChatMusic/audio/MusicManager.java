package dev.klash.simpleVoiceChatMusic.audio;

import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import de.maxhenkel.voicechat.api.Group;
import dev.klash.simpleVoiceChatMusic.SimpleVoiceChatMusic;
import dev.lavalink.youtube.YoutubeAudioSourceManager;
import dev.lavalink.youtube.clients.AndroidVr;
import dev.lavalink.youtube.clients.Music;
import dev.lavalink.youtube.clients.Web;
import dev.lavalink.youtube.clients.WebEmbedded;
import org.bukkit.Server;

import java.util.HashMap;
import java.util.UUID;

public class MusicManager {
    private static final MusicManager instance = new MusicManager();
    public AudioPlayerManager playerManager;
    private final HashMap<UUID, GroupManager> groups = new HashMap<>();

    public MusicManager() {
        SimpleVoiceChatMusic.LOGGER.info("Loading sources...");
        this.playerManager = new DefaultAudioPlayerManager();

        // allow hotswapping EQ levels
        this.playerManager.getConfiguration().setFilterHotSwapEnabled(true);

        // YoutubeAudioSourceManager must be registered BEFORE registerRemoteSources: the
        // latter's HttpAudioSourceManager claims any http/https URL (including YouTube
        // playlist URLs), fails to parse the HTML as audio, and throws before
        // YoutubeAudioSourceManager ever gets a chance to handle it.
        // Client identities: AndroidVr avoids YouTube's player-script cipher extraction
        // (which the Tv/TvHtml5Embedded clients need and this library version can't parse),
        // and is accepted by YouTube's Innertube player API where Ios/Web alone were
        // rejected with HTTP 400 in testing.
        YoutubeAudioSourceManager ytSourceManager = new YoutubeAudioSourceManager(
                new Music(), new AndroidVr(), new Web(), new WebEmbedded()
        );
        this.playerManager.registerSourceManager(ytSourceManager);

        AudioSourceManagers.registerRemoteSources(
                this.playerManager,
                // we will load v2 of yt music player
                com.sedmelluq.discord.lavaplayer.source.youtube.YoutubeAudioSourceManager.class
        );
        SimpleVoiceChatMusic.LOGGER.info("Loaded all sources!");
    }

    public static MusicManager getInstance() {
        return instance;
    }

    public GroupManager getGroup(Group group, Server server) {
        if (groups.containsKey(group.getId())) {
            return groups.get(group.getId());
        } else {
            GroupManager gm = new GroupManager(group, playerManager.createPlayer(), server);
            groups.put(group.getId(), gm);
            return gm;
        }
    }

    public GroupManager deleteGroup(Group group) {
        return groups.remove(group.getId());
    }

    /**
     * Destroys all groups
     */
    public void cleanup() {
        for (GroupManager gm : groups.values()) {
            gm.cleanup();
        }

        groups.clear();
    }
}