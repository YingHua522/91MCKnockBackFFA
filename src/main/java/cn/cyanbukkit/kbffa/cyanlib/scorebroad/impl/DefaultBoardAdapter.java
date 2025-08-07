package cn.cyanbukkit.kbffa.cyanlib.scorebroad.impl;


import cn.cyanbukkit.kbffa.cyanlib.scorebroad.BoardAdapter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;


public class DefaultBoardAdapter implements BoardAdapter {

    @Override
    public String getTitle() {
        return "qwq";
    }

    @Override
    public List<String> getStrings(Player p) {
        return Arrays.asList("qwq");
    }


}
