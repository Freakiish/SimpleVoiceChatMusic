package dev.klash.simpleVoiceChatMusic.audio;

import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import dev.klash.simpleVoiceChatMusic.util.Text;
import org.bukkit.entity.Player;

import java.util.List;

public class PlayLoadHandler extends SearchLoadHandler{
    public PlayLoadHandler(Player source, GroupManager group) {
        super(source, group);
    }

    @Override
    public void playlistLoaded(AudioPlaylist playlist) {
        if (playlist.isSearchResult()) {
            super.trackLoaded(playlist.getTracks().get(0));
            return;
        }

        List<AudioTrack> tracks = playlist.getTracks();
        for (AudioTrack track : tracks) {
            group.enqueueSong(track);
        }

        if (source != null) {
            group.broadcast(
                    Text.literal(source.getName() + " queued playlist \"" + playlist.getName() + "\" (" + tracks.size() + " tracks)")
            );
        }
    }
}
