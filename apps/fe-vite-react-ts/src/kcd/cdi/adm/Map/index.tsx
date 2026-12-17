import React from "react";
import { Map as OlMap, View } from "ol";
import { fromLonLat } from "ol/proj";
import { OSM } from "ol/source";
import TileLayer from "ol/layer/Tile";
import "ol/ol.css";

const EPSG4326_YONGSAN = [127.0, 37.5];

export default function Map() {
    const mapRef = React.useRef<HTMLDivElement>(null);

    React.useEffect(() => {
        if (!mapRef.current) return;

        const map = new OlMap({
            target: mapRef.current,
            layers: [
                new TileLayer({
                    source: new OSM(),
                }),
            ],
            view: new View({
                center: fromLonLat(EPSG4326_YONGSAN),
                zoom: 12,
            }),
        });

        return () => {
            map.dispose();
        };
    }, []);

    return <div ref={mapRef} style={{ width: '100%', height: '100%' }} />;
}