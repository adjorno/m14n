import React from 'react';

// The same shape as design/logo/logo-dark.svg
const SHAPE =
    'M12 16H33L50 41 67 16H88V60H95V68H81V76H88V84H69V76H62V68H76V60H69V39L56 58H44L31 39V60H38V68H24V76H31V84H12V76H5V68H19V60H12Z';

export const Logo = ({ height, color, style }) => (
    <svg viewBox="5 16 90 68" height={height} style={style}>
        <path fill={color} d={SHAPE} />
    </svg>
);
