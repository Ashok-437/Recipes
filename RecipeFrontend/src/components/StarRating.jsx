import React from 'react';
import './StarRating.css';

const StarRating = ({ rating }) => {
    if (rating === null) {
        return <span className="no-rating">N/A</span>;
    }

    const fullStars = Math.floor(rating);
    const hasHalfStar = rating % 1 >= 0.5;
    const emptyStars = 5 - fullStars - (hasHalfStar ? 1 : 0);
    const stars = [];

    for (let i = 0; i < fullStars; i++) {
        stars.push(<span key={`full-${i}`} className="star full">&#9733;</span>);
    }
    if (hasHalfStar) {
        stars.push(<span key="half" className="star half">&#9733;</span>);
    }
    for (let i = 0; i < emptyStars; i++) {
        stars.push(<span key={`empty-${i}`} className="star empty">&#9734;</span>);
    }

    return <div className="star-rating">{stars}</div>;
};

export default StarRating;