import React, { useState } from 'react';
import './RecipeDetailDrawer.css';

const RecipeDetailDrawer = ({ recipe, onClose }) => {
    const [showFullTime, setShowFullTime] = useState(false);

    if (!recipe) return null;

    // Parse nutrients if it's a string
    let nutrients = recipe.nutrients;
    if (typeof nutrients === 'string') {
        try {
            nutrients = JSON.parse(nutrients);
        } catch {
            nutrients = {};
        }
    }

    const {
        title,
        cuisine,
        description,
        totalTime,
        prepTime,
        cookTime,
        rating,
        calories,
        serves
    } = recipe;

    return (
        <div className="drawer-overlay" onClick={onClose}>
            <div className="drawer-container" onClick={e => e.stopPropagation()}>
                <div className="drawer-header">
                    <h2 style={{ marginBottom: '8px' }}>{title}</h2>
                    <button className="close-btn" onClick={onClose}>&times;</button>
                </div>
                <p className="cuisine" style={{ marginBottom: '16px', fontStyle: 'italic', color: '#555' }}>{cuisine}</p>
                <div className="drawer-content">
                    <div className="detail-item">
                        <strong>Description:</strong>
                        <p>{description}</p>
                    </div>
                    <div className="detail-item">
                        <strong>Total Time:</strong>
                        <span>{totalTime} mins</span>
                        {totalTime && (
                            <span
                                className="expand-icon"
                                onClick={() => setShowFullTime(!showFullTime)}
                                style={{ cursor: 'pointer', marginLeft: '8px' }}
                            >
                                {showFullTime ? '▲' : '▼'}
                            </span>
                        )}
                        {showFullTime && (
                            <div className="time-details">
                                <p>Prep Time: {prepTime ? `${prepTime} mins` : 'N/A'}</p>
                                <p>Cook Time: {cookTime ? `${cookTime} mins` : 'N/A'}</p>
                            </div>
                        )}
                    </div>
                    <div className="detail-item">
                        <strong>Rating:</strong> <span>{rating}</span>
                    </div>
                    <div className="detail-item">
                        <strong>Calories:</strong> <span>{calories} kcal</span>
                    </div>
                    <div className="detail-item">
                        <strong>Serves:</strong> <span>{serves}</span>
                    </div>
                    {nutrients && Object.keys(nutrients).length > 0 && (
                        <div className="detail-section">
                            <h3>Nutrition Facts</h3>
                            <table className="nutrition-table">
                                <tbody>
                                    {Object.entries(nutrients).map(([key, value]) => (
                                        <tr key={key}>
                                            <td>
                                                {key
                                                    .replace(/([A-Z])/g, ' $1')
                                                    .replace(/^./, str => str.toUpperCase())
                                                    .replace('Content', '')}
                                            </td>
                                            <td>{value}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default RecipeDetailDrawer;