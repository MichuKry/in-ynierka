package pl.wycena.rolet.model;

import java.util.Objects;

// kolorystyka rolety (1 kolor lub 6 osobnych elementów)
public class BlindColours {

    private String boxOut = "";
    private String boxIn = "";
    private String profile = "";
    private String botList = "";
    private String leaders = "";
    private String adapter = "";

    public BlindColours() {
    }

    public BlindColours(String singleColour) {
        this.boxOut = singleColour;
        this.boxIn = singleColour;
        this.profile = singleColour;
        this.botList = singleColour;
        this.leaders = singleColour;
        this.adapter = singleColour;
    }

    // jednolity kolor na wszystkich elementach
    public boolean isWholeColour() {
        boolean sameBox = Objects.equals(boxOut, boxIn);
        return Objects.equals(boxOut, boxIn)
                && Objects.equals(boxOut, profile)
                && Objects.equals(boxOut, botList)
                && Objects.equals(boxOut, leaders)
                && Objects.equals(boxOut, adapter);
    }

    public String getBoxOut() {
        return boxOut;
    }

    public void setBoxOut(String boxOut) {
        this.boxOut = boxOut;
    }

    public String getBoxIn() {
        return boxIn;
    }

    public void setBoxIn(String boxIn) {
        this.boxIn = boxIn;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getBotList() {
        return botList;
    }

    public void setBotList(String botList) {
        this.botList = botList;
    }

    public String getLeaders() {
        return leaders;
    }

    public void setLeaders(String leaders) {
        this.leaders = leaders;
    }

    public String getAdapter() {
        return adapter;
    }

    public void setAdapter(String adapter) {
        this.adapter = adapter;
    }
}
