import React, { useState, useEffect } from 'react';
import RecipeTable from './components/RecipeTable';
import RecipeDetailDrawer from './components/RecipeDetailDrawer';
import PaginationControls from './components/PaginationControls';
import FilterBar from './components/FilterBar';

import './App.css'; // For basic styling

const API_BASE_URL = 'http://localhost:8080/api'; 

const App = () => {
    const [recipes, setRecipes] = useState([]);
    const [currentPage, setCurrentPage] = useState(1);
    const [limit, setLimit] = useState(10);
    const [totalRecipes, setTotalRecipes] = useState(0);
    const [selectedRecipe, setSelectedRecipe] = useState(null);
    const [filters, setFilters] = useState({});
    const [loading, setLoading] = useState(false);
    const [noResults, setNoResults] = useState(false);

    useEffect(() => {
        fetchRecipes();
    }, [currentPage, limit]);

    const fetchRecipes = async (searchFilters = {}) => {
        setLoading(true);
        setNoResults(false);
        try {
            const queryParams = new URLSearchParams();
            queryParams.append('page', currentPage);
            queryParams.append('limit', limit);

            // Add search filters if they exist
            if (Object.keys(searchFilters).length > 0) {
                Object.entries(searchFilters).forEach(([key, value]) => {
                    if (value) {
                        queryParams.append(key, value);
                    }
                });
                const response = await fetch(`${API_BASE_URL}/recipes/search?${queryParams.toString()}`);
                const data = await response.json();
                setRecipes(data.data);
                setNoResults(data.data.length === 0);
            } else {
                const response = await fetch(`${API_BASE_URL}/recipes?${queryParams.toString()}`);
                const data = await response.json();
                setRecipes(data.data);
                setTotalRecipes(data.total);
                setNoResults(data.data.length === 0);
            }
        } catch (error) {
            console.error('Failed to fetch recipes:', error);
            setRecipes([]);
            setTotalRecipes(0);
            setNoResults(true);
        } finally {
            setLoading(false);
        }
    };

    const handleFilterChange = (newFilters) => {
        setFilters(newFilters);
        setCurrentPage(1); // Reset to first page on new search
        fetchRecipes(newFilters);
    };

    const handleRowClick = (recipe) => {
        setSelectedRecipe(recipe);
    };

    const handleCloseDrawer = () => {
        setSelectedRecipe(null);
    };

    const handlePageChange = (newPage) => {
        setCurrentPage(newPage);
    };

    const handleLimitChange = (newLimit) => {
        setLimit(newLimit);
        setCurrentPage(1); // Reset to first page when limit changes
    };

    return (
        <div className="app-container">
            <h1 className="main-title">Recipe Browser</h1>
            <FilterBar onFilterChange={handleFilterChange} />
            {loading ? (
                <div className="loading-message">Loading recipes...</div>
            ) : noResults ? (
                <div className="fallback-message">No recipes found. Please try a different search.</div>
            ) : (
                <>
                    <RecipeTable
                        recipes={recipes}
                        onRowClick={handleRowClick}
                    />
                    <PaginationControls
                        currentPage={currentPage}
                        limit={limit}
                        total={totalRecipes}
                        onPageChange={handlePageChange}
                        onLimitChange={handleLimitChange}
                    />
                </>
            )}
            {selectedRecipe && (
                <RecipeDetailDrawer
                    recipe={selectedRecipe}
                    onClose={handleCloseDrawer}
                />
            )}
        </div>
    );
};

export default App;