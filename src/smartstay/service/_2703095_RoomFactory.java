package smartstay.service;

import smartstay.model._2703095_BedType;
import smartstay.model._2703095_DeluxeRoom;
import smartstay.model._2703095_FamilySuiteRoom;
import smartstay.model._2703095_Room;
import smartstay.model._2703095_RoomType;
import smartstay.model._2703095_StandardRoom;
import smartstay.model._2703095_SuiteRoom;

// subclass for a given room type

public final class _2703095_RoomFactory {

    private _2703095_RoomFactory() { }   


    public static _2703095_Room createRoom(_2703095_RoomType type, String roomId, _2703095_BedType bedType) {
        switch (type) {
            case STANDARD:
                return new _2703095_StandardRoom(roomId, bedType);
            case DELUXE:
                return new _2703095_DeluxeRoom(roomId, bedType);
            case SUITE:
                return new _2703095_SuiteRoom(roomId, bedType);
            case FAMILY_SUITE:
                return new _2703095_FamilySuiteRoom(roomId, bedType);
            default:
                throw new IllegalArgumentException("Unknown room type: " + type);
        }
    }
}