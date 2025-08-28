import React, { useState } from 'react';
import './FilterBar.css';

const FilterBar = ({ onFilterChange }) => {
    const [title, setTitle] = useState('');
    const [cuisine, setCuisine] = useState('');
    const [ratingOperator, setRatingOperator] = useState('>=');
    const [ratingValue, setRatingValue] = useState('');

    const handleSearch = (e) => {
        e.preventDefault();
        const filters = {};
        if (title) filters.title = title;
        if (cuisine) filters.cuisine = cuisine;
        if (ratingValue) filters.rating = `${ratingOperator}${ratingValue}`;
        onFilterChange(filters);
    };

    const handleReset = () => {
        setTitle('');
        setCuisine('');
        setRatingOperator('>=');
        setRatingValue('');
        onFilterChange({});
    };

    return (
        <form className="filter-bar" onSubmit={handleSearch}>
            <input
                type="text"
                placeholder="Search by Title"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
            />
            <input
                type="text"
                placeholder="Filter by Cuisine"
                value={cuisine}
                onChange={(e) => setCuisine(e.target.value)}
            />
            <select
                value={ratingOperator}
                onChange={(e) => setRatingOperator(e.target.value)}
            >
                <option value=">=">&ge;</option>
                <option value="<=">&le;</option>
                <option value=">">&gt;</option>
                <option value="<">&lt;</option>
                <option value="=">=</option>
            </select>
            <input
                type="number"
                placeholder="Rating"
                step="0.1"
                min="0"
                max="5"
                value={ratingValue}
                onChange={(e) => setRatingValue(e.target.value)}
            />
            <button type="submit">Search</button>
            <button type="button" onClick={handleReset} style={{ backgroundColor: '#dc3545', color: 'white' }}>
                Reset
            </button>
        </form>
    );
};

export default FilterBar;