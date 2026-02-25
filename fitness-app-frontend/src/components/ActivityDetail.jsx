import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router'; // Use 'react-router-dom' if using v6+
import { Box, Card, CardContent, Typography, CircularProgress } from '@mui/material';
import { getActivity, getRecommendation } from '../services/api'; // Ensure this is imported

const ActivityDetail = () => {
  const { id } = useParams();
  const [activity, setActivity] = useState(null);
  const [loading, setLoading] = useState(true);
const [recommendation,setRecommendation]=useState(null);

  useEffect(() => {
    const fetchRecommendation= async () => {
      try {
        setLoading(true);
        const response = await getRecommendation(id);
        console.log("Detail Response:", response.data);
        setRecommendation(response.data);
      } catch (error) {
        console.error("Error fetching activity detail:", error);
      } finally {
        setLoading(false);
      }
    };

    const fetchActivityDetail=async()=>{
        try{
            const response =await getActivity(id);
            console.log("Activity response:",response.data);
            setActivity(response.data)
        } catch(error) {
            console.log(error)
        }
    }

    if (id) fetchRecommendation();
    fetchActivityDetail();
  }, [id]);

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', mt: 4 }}>
        <CircularProgress />
      </Box>
    );
  }

  if (!recommendation) {
    return <Typography sx={{ m: 2 }}>Activity not found.</Typography>;
  }

  return (
   <Box sx={{ p: 2 }}>
      
{activity && (
      <Card sx={{ mb: 3 }}>
        <CardContent>
          <Typography variant='h5' gutterBottom>
            {activity.type}
          </Typography>
          <Typography variant='body1'>
            <strong>Duration:</strong> {activity.duration} mins
          </Typography>
          <Typography variant='body1'>
            <strong>Calories Burned:</strong> {activity.caloriesBurned}
          </Typography>
        </CardContent>
      </Card>)} 
      {/* AI Recommendation Section */}
      {recommendation && (
        <Card>
          <CardContent>
            <Typography variant="h6" gutterBottom>
              AI Recommendation
            </Typography>
            <Typography variant="subtitle1" sx={{ fontWeight: 'bold', mt: 1 }}>
              Analysis
            </Typography>
            <Typography variant="body2" paragraph>
              {recommendation.recommendation || "No analysis available."}
            </Typography>

            <Typography variant="subtitle1" sx={{ fontWeight: 'bold' }}>
              Improvements
            </Typography>
            {/* Fixed the mapping logic to use 'improvement' from the loop */}
            {recommendation.improvements?.map((improvement, index) => (
              <Typography key={index} variant="body2" sx={{ ml: 2, mb: 0.5 }}>
                • {improvement}
              </Typography>
            ))}

  <Typography variant="subtitle1" sx={{ fontWeight: 'bold' }}>
              Suggestions
            </Typography>
            {/* Fixed the mapping logic to use 'improvement' from the loop */}
            {recommendation.suggestions?.map((suggestion, index) => (
              <Typography key={index} variant="body2" sx={{ ml: 2, mb: 0.5 }}>
                • {suggestion}
              </Typography>
            ))}

  <Typography variant="subtitle1" sx={{ fontWeight: 'bold' }}>
             Safety
            </Typography>
            {/* Fixed the mapping logic to use 'improvement' from the loop */}
            {recommendation.safety?.map((safetyTip, index) => (
              <Typography key={index} variant="body2" sx={{ ml: 2, mb: 0.5 }}>
                • {safetyTip}
              </Typography>
            ))}


          </CardContent>
        </Card>
      )}
    </Box>
  );
};

export default ActivityDetail;