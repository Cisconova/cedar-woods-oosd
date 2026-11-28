package uk.ac.uwe.cedarwoods.model;

/**
 * Builds the Cedar Woods site as shown in Figure 1 of the brief:
 * 3 cabins (Hilltop), 7 geodesic domes (Woodland), 5 yurts (Meadow)
 * and 5 Airstreams (Lakeview). No persistence is required, so the
 * site is rebuilt every time the application starts.
 */
public final class SiteFactory {

    private SiteFactory() {
    }

    public static CedarWoodsSite createCedarWoods() {
        CedarWoodsSite site = new CedarWoodsSite();
        site.addArea(buildArea("Hilltop",
                "Hilltop views over the whole estate, with amazing sunrises and sunsets.",
                AccommodationType.CABIN, 3,
                "A traditional cosy log cabin with a small kitchen and shower room. "
                        + "Outdoor space with fire pit and barbecue."));
        site.addArea(buildArea("Woodland",
                "A woodland area echoing with the sounds of nature and wildlife.",
                AccommodationType.GEODESIC_DOME, 7,
                "An eco-friendly geodesic dome with large windows for stargazing. "
                        + "Outdoor space with pizza oven."));
        site.addArea(buildArea("Meadow",
                "A peaceful, open meadow full of wildflowers.",
                AccommodationType.YURT, 5,
                "A circular canvas yurt with a wood-burning stove and handmade furniture."));
        site.addArea(buildArea("Lakeview",
                "Along the lake's edge, with tranquil waterfront views.",
                AccommodationType.AIRSTREAM, 5,
                "A retro Airstream trailer with modern kitchen and a deck facing the lake."));
        return site;
    }

    private static Area buildArea(String name, String description, AccommodationType type,
                                  int count, String unitDescription) {
        Area area = new Area(name, description, type);
        for (int number = 1; number <= count; number++) {
            area.addAccommodation(AccommodationFactory.create(type, number, unitDescription));
        }
        return area;
    }
}
