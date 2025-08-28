import React from 'react';
import StarRating from './StarRating';
import './RecipeTable.css';

const RecipeTable = ({ recipes, onRowClick }) => {
    return (
        <div className="table-container">
            <table className="recipe-table">
                <thead>
                    <tr>
                        <th>Title</th>
                        <th>Cuisine</th>
                        <th>Rating</th>
                        <th>Total Time</th>
                        <th>Serves</th>
                    </tr>
                </thead>
                <tbody>
                    {recipes.map(recipe => (
                        <tr key={recipe.id} onClick={() => onRowClick(recipe)}>
                            <td className="truncate-title" title={recipe.title}>
                                {recipe.title}
                            </td>
                            <td>{recipe.cuisine}</td>
                            <td>
                                <StarRating rating={recipe.rating} />
                            </td>
                            <td>{recipe.totalTime} mins</td>
                            <td>{recipe.serves}</td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
};

export default RecipeTable;