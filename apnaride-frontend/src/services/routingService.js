// Advanced Routing Service with OSRM (Free routing API)
// Provides turn-by-turn directions and route optimization

const OSRM_API = 'https://router.project-osrm.org/route/v1/driving';

/**
 * Get route between two points using OSRM (free routing service)
 * @param {Array} start - [lat, lng]
 * @param {Array} end - [lat, lng]
 * @returns {Promise} Route data with polyline and instructions
 */
export async function getRoute(start, end) {
    try {
        const url = `${OSRM_API}/${start[1]},${start[0]};${end[1]},${end[0]}?overview=full&geometries=geojson&steps=true`;
        
        const response = await fetch(url);
        const data = await response.json();
        
        if (data.code !== 'Ok' || !data.routes || data.routes.length === 0) {
            throw new Error('No route found');
        }
        
        const route = data.routes[0];
        
        return {
            coordinates: route.geometry.coordinates.map(coord => [coord[1], coord[0]]), // Convert to [lat, lng]
            distance: route.distance, // meters
            duration: route.duration, // seconds
            steps: route.legs[0].steps.map(step => ({
                instruction: step.maneuver.type,
                distance: step.distance,
                duration: step.duration,
                name: step.name || 'Unnamed road'
            }))
        };
    } catch (error) {
        console.error('Routing error:', error);
        // Fallback to straight line if routing fails
        return {
            coordinates: [start, end],
            distance: calculateDistance(start, end) * 1000,
            duration: 0,
            steps: []
        };
    }
}

/**
 * Calculate distance between two points (Haversine formula)
 * Supports both signatures:
 *  - calculateDistance([lat,lng], [lat,lng])
 *  - calculateDistance(lat1, lng1, lat2, lng2)
 * Returns distance in kilometers
 */
export function calculateDistance(a, b, c, d) {
    let lat1, lon1, lat2, lon2;
    if (Array.isArray(a) && Array.isArray(b)) {
        [lat1, lon1] = a;
        [lat2, lon2] = b;
    } else {
        lat1 = a; lon1 = b; lat2 = c; lon2 = d;
    }

    const R = 6371; // Earth's radius in km
    const dLat = toRad(lat2 - lat1);
    const dLon = toRad(lon2 - lon1);

    const A = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
              Math.cos(toRad(lat1)) * Math.cos(toRad(lat2)) *
              Math.sin(dLon / 2) * Math.sin(dLon / 2);

    const C = 2 * Math.atan2(Math.sqrt(A), Math.sqrt(1 - A));
    return R * C;
}

function toRad(degrees) {
    return degrees * (Math.PI / 180);
}

/**
 * Smooth animation between two positions
 * @param {Array} start - [lat, lng]
 * @param {Array} end - [lat, lng]
 * @param {number} duration - Animation duration in ms
 * @param {Function} callback - Called with interpolated position
 */
export function animateMarker(start, end, duration, callback) {
    const startTime = Date.now();
    
    function update() {
        const elapsed = Date.now() - startTime;
        const progress = Math.min(elapsed / duration, 1);
        
        // Easing function for smooth movement
        const eased = easeInOutCubic(progress);
        
        const lat = start[0] + (end[0] - start[0]) * eased;
        const lng = start[1] + (end[1] - start[1]) * eased;
        
        callback([lat, lng]);
        
        if (progress < 1) {
            requestAnimationFrame(update);
        }
    }
    
    requestAnimationFrame(update);
}

function easeInOutCubic(t) {
    return t < 0.5
        ? 4 * t * t * t
        : 1 - Math.pow(-2 * t + 2, 3) / 2;
}

/**
 * Format duration to human-readable string
 * @param {number} seconds
 * @returns {string}
 */
export function formatDuration(seconds) {
    if (seconds < 60) {
        return `${Math.round(seconds)} sec`;
    }
    const minutes = Math.floor(seconds / 60);
    if (minutes < 60) {
        return `${minutes} min`;
    }
    const hours = Math.floor(minutes / 60);
    const remainingMinutes = minutes % 60;
    return `${hours}h ${remainingMinutes}m`;
}

/**
 * Format distance to human-readable string
 * @param {number} meters
 * @returns {string}
 */
export function formatDistance(meters) {
    if (meters < 1000) {
        return `${Math.round(meters)} m`;
    }
    return `${(meters / 1000).toFixed(1)} km`;
}
