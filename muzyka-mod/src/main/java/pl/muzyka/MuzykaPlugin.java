package pl.muzyka;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.VolumeCategory;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MergeClientSoundEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStoppedEvent;

/** Wtyczka Simple Voice Chat – daje dostęp do API serwera voicechatu. */
public class MuzykaPlugin implements VoicechatPlugin {
    public static final String KATEGORIA = "muzyka";

    private static volatile VoicechatServerApi api;

    public static VoicechatServerApi api() {
        return api;
    }

    @Override
    public String getPluginId() {
        return MuzykaMod.ID;
    }

    @Override
    public void initialize(VoicechatApi voicechatApi) {
        MuzykaMod.LOG.info("Wtyczka muzyki dla Simple Voice Chat załadowana");
    }

    @Override
    public void registerEvents(EventRegistration reg) {
        reg.registerEvent(VoicechatServerStartedEvent.class, e -> {
            api = e.getVoicechat();
            // osobny suwak "Muzyka" w ustawieniach głośności voicechatu (klawisz V)
            VolumeCategory kategoria = api.volumeCategoryBuilder()
                    .setId(KATEGORIA)
                    .setName("Muzyka")
                    .setDescription("Muzyka puszczana komendą /muzyka")
                    .setIcon(ikona())
                    .build();
            api.registerVolumeCategory(kategoria);
        });
        // klient: dokłada dźwięk z komputera (/spotify) do mikrofonu
        reg.registerEvent(MergeClientSoundEvent.class, e -> {
            short[] ramka = DzwiekPC.ramka();
            if (ramka != null) {
                e.mergeAudio(ramka);
            }
        });
        reg.registerEvent(VoicechatServerStoppedEvent.class, e -> {
            Odtwarzacz.zatrzymajWszystko();
            api = null;
        });
    }

    /** Ikona 16x16 (ARGB): nutka. */
    private static int[][] ikona() {
        String[] wzor = {
                "................",
                "......#######...",
                "......#######...",
                "......#.....#...",
                "......#.....#...",
                "......#.....#...",
                "......#.....#...",
                "......#.....#...",
                "......#.....#...",
                "......#...###...",
                "...####..####...",
                "..#####..####...",
                "..#####...##....",
                "...###..........",
                "................",
                "................",
        };
        int[][] px = new int[16][16];
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                px[x][y] = wzor[y].charAt(x) == '#' ? 0xFFFFFFFF : 0;
            }
        }
        return px;
    }
}
