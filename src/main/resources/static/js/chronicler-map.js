/*
 * Draws every .chronicler-map on the page with Leaflet. The page states what to draw in a hidden
 * list inside the element:
 *   data-line="x,y x,y ..." (data-title, data-href, data-miles, data-members)  a way, with a popup
 *     data-continued: another way of the same endeavor, drawn in its colour
 *   data-label="..." data-at="x,y" (data-href)                  a labelled point
 *   data-marker="x,y" data-label="..."                          the place the page is about
 * Endeavors come oldest first: the newest is drawn on top in COLOR, older ones fade towards OLDEST.
 * A labelled point takes the colour of its way; on several ways, that of the newest.
 * Coordinates are pixels of the largest zoom level, origin top left. The tiles are the instance's
 * av_tiles/, a TMS pyramid of 256-pixel tiles.
 */
(function () {
  'use strict';

  var TILE_SIZE = 256;
  var COLOR = '#9c1818';
  var OLDEST = '#a8a8a8';
  var CROWDED = 15;

  function point(text) {
    var xy = text.split(',');
    return [parseFloat(xy[1]), parseFloat(xy[0])];
  }

  function line(text) {
    return text.trim().split(/\s+/).map(point);
  }

  function escape(text) {
    var div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
  }

  function link(text, href) {
    return href ? '<a href="' + escape(href) + '">' + escape(text) + '</a>' : escape(text);
  }

  function crs(maxZoom) {
    var scale = 1 / Math.pow(2, maxZoom);
    return L.extend({}, L.CRS.Simple, {transformation: new L.Transformation(scale, 0, scale, 0)});
  }

  function tiles(minZoom, maxZoom) {
    var size = TILE_SIZE * Math.pow(2, maxZoom);
    var layer = L.tileLayer('', {
      minZoom: minZoom,
      maxZoom: maxZoom + 1,
      maxNativeZoom: maxZoom,
      noWrap: true,
      bounds: L.latLngBounds([0, 0], [size, size])
    });
    layer.getTileUrl = function (coords) {
      var tmsY = Math.pow(2, coords.z) - 1 - coords.y;
      return '../av_tiles/' + coords.z + '/' + coords.x + '/' + tmsY + '.png';
    };
    return layer;
  }

  /* The colour of way index of count: OLDEST for the first, COLOR for the last. */
  function shade(index, count) {
    if (count < 2) {
      return COLOR;
    }
    var t = index / (count - 1);
    var mix = function (i) {
      var from = parseInt(OLDEST.substr(i, 2), 16);
      var to = parseInt(COLOR.substr(i, 2), 16);
      return ('0' + Math.round(from + (to - from) * t).toString(16)).slice(-2);
    };
    return '#' + mix(1) + mix(3) + mix(5);
  }

  function label(map, at, text, href, color) {
    L.circleMarker(at, {radius: 3, color: color, weight: 1, fillOpacity: 1})
      .bindTooltip(link(text, href), {permanent: true, direction: 'right', className: 'chronicler-map-label', interactive: !!href})
      .bindPopup(link(text, href))
      .addTo(map);
  }

  /* Many labels only show from near enough; until then a point shows its name when clicked. */
  function thinOut(map, element, count, maxZoom) {
    if (count <= CROWDED) {
      return;
    }
    var update = function () {
      element.classList.toggle('chronicler-map-crowded', map.getZoom() < maxZoom - 1);
    };
    map.on('zoomend', update);
    update();
  }

  function draw(element) {
    var minZoom = parseInt(element.getAttribute('data-min-zoom'), 10) || 0;
    var maxZoom = parseInt(element.getAttribute('data-max-zoom'), 10);
    var map = L.map(element, {crs: crs(maxZoom), minZoom: minZoom, maxZoom: maxZoom + 1, attributionControl: true});
    map.attributionControl.setPrefix('<a href="https://leafletjs.com">Leaflet</a>');
    var attribution = element.getAttribute('data-attribution');
    if (attribution) {
      map.attributionControl.addAttribution(escape(attribution));
    }
    tiles(minZoom, maxZoom).addTo(map);

    var size = TILE_SIZE * Math.pow(2, maxZoom);
    map.setMaxBounds(L.latLngBounds([0, 0], [size, size]).pad(0.1));
    var bounds = L.latLngBounds([]);
    var labelled = {};
    var labels = 0;
    var marker = null;
    var ways = element.querySelectorAll('li[data-line]:not([data-continued])').length;
    var way = 0;
    var color = COLOR;
    element.querySelectorAll('li').forEach(function (item) {
      var data = item.dataset;
      if (data.line) {
        var title = link(data.title || '', data.href) +
          (data.members ? '<br>' + escape(data.members) : '') +
          (data.miles ? '<br>' + escape(data.miles) : '');
        if (!('continued' in data)) {
          color = shade(way++, ways);
        }
        var polyline = L.polyline(line(data.line), {color: color, weight: 3}).bindPopup(title).addTo(map);
        bounds.extend(polyline.getBounds());
      } else if (data.marker) {
        marker = point(data.marker);
        L.circleMarker(marker, {radius: 7, color: COLOR, weight: 2, fillOpacity: 0.6})
          .bindTooltip(escape(data.label || ''), {permanent: true, direction: 'right', className: 'chronicler-map-label'})
          .addTo(map);
      } else if (data.label && data.at) {
        /* A place seen again moves to the end with the newer colour, so it is drawn on top. */
        var key = data.label + '@' + data.at;
        delete labelled[key];
        labelled[key] = {at: point(data.at), text: data.label, href: data.href, color: color};
        bounds.extend(point(data.at));
      }
    });

    Object.keys(labelled).forEach(function (key) {
      var place = labelled[key];
      label(map, place.at, place.text, place.href, place.color);
      labels++;
    });

    thinOut(map, element, labels, maxZoom);
    if (marker) {
      map.setView(marker, Math.max(minZoom, maxZoom - 2));
    } else if (bounds.isValid()) {
      map.fitBounds(bounds, {padding: [30, 30]});
    } else {
      map.fitBounds([[0, 0], [size, size]]);
    }
  }

  document.querySelectorAll('.chronicler-map').forEach(draw);
})();
