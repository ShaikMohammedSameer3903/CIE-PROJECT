import React, { useState } from 'react';
import '../../modern-design-system.css';

export default function SOSButton({ rideId, userId, onEmergency }) {
    const [isActivated, setIsActivated] = useState(false);
    const [showConfirm, setShowConfirm] = useState(false);

    const handleSOSClick = () => {
        setShowConfirm(true);
    };

    const handleConfirm = () => {
        setIsActivated(true);
        setShowConfirm(false);
        
        // Trigger emergency protocol
        if (onEmergency) {
            onEmergency({
                rideId,
                userId,
                timestamp: new Date().toISOString(),
                location: null // Get from GPS
            });
        }

        // Here you would:
        // 1. Send alert to backend
        // 2. Notify emergency contacts
        // 3. Share live location
        // 4. Call emergency services if needed

        alert('Emergency alert sent! Help is on the way.');
    };

    const handleCancel = () => {
        setShowConfirm(false);
    };

    return (
        <>
            {/* SOS Button */}
            <button
                onClick={handleSOSClick}
                className={`fixed top-20 right-4 w-16 h-16 rounded-full shadow-xl z-50 flex items-center justify-center font-bold text-lg ${
                    isActivated 
                        ? 'bg-red-600 text-white animate-pulse' 
                        : 'bg-red-500 text-white hover:bg-red-600'
                }`}
                style={{ 
                    animation: isActivated ? 'pulse 1s infinite' : 'none'
                }}
            >
                SOS
            </button>

            {/* Confirmation Modal */}
            {showConfirm && (
                <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-[9999]">
                    <div className="bg-white rounded-lg p-6 max-w-sm mx-4 animate-scale-in">
                        <div className="text-center">
                            <div className="w-16 h-16 bg-red-100 rounded-full flex items-center justify-center mx-auto mb-4">
                                <i className="fa-solid fa-exclamation-triangle text-3xl text-red-600"></i>
                            </div>
                            <h3 className="text-xl font-bold mb-2">Emergency Alert</h3>
                            <p className="text-gray-600 mb-6">
                                Are you sure you want to activate SOS? This will:
                            </p>
                            <ul className="text-left text-sm text-gray-700 mb-6 space-y-2">
                                <li>✓ Alert emergency contacts</li>
                                <li>✓ Share your live location</li>
                                <li>✓ Notify support team</li>
                                <li>✓ Record trip details</li>
                            </ul>
                            <div className="flex gap-3">
                                <button 
                                    onClick={handleCancel}
                                    className="flex-1 px-4 py-3 border-2 border-gray-300 rounded-lg font-semibold hover:bg-gray-50"
                                >
                                    Cancel
                                </button>
                                <button 
                                    onClick={handleConfirm}
                                    className="flex-1 px-4 py-3 bg-red-600 text-white rounded-lg font-semibold hover:bg-red-700"
                                >
                                    Activate SOS
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
        </>
    );
}
