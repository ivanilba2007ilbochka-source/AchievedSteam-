package com.achieveSteam.backend.DTO.Steam.Profile;

import java.util.List;

public record FriendListResponse(FriendsList friendslist) {

    public record FriendsList (List<Friends> friends){}
    public record Friends(
            Long steamid,
            String relationship,
            Long friend_since
    ) {
    }
}
